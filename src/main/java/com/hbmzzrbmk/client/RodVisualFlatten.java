package com.hbmzzrbmk.client;

import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 把 NTM 注册给控制棒的那些 TESR 换成 {@link FlushRodRenderer}。
 *
 * <p>为什么不去改 {@code level}：{@code level} 是物理量（反应性倍率、控制台读数、
 * reasim 耗电全靠它），每 tick 钉死会让整根棒瞬移、读数跳变。这里只在渲染入口
 * 临时把两个只用于模型位移的字段按帧归零，于是“棒能拔、但不抬起来”，
 * 服务端还是原版那套 18 秒。</p>
 *
 * <p>覆盖范围：NTM 给手动 / 自动 / 慢化 / reasim 这些控制棒注册的都是同一个
 * {@code com.hbm.render.tileentity.RenderRBMKControlRod} 实例，所以直接遍历
 * {@code TileEntityRendererDispatcher} 的渲染器表，凡是这个类的条目都包一层，
 * 衍生列自然一起生效。</p>
 */
@SideOnly(Side.CLIENT)
public final class RodVisualFlatten {

    private static final String ROD_TE = "com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl";
    private static final String ROD_RENDERER = "com.hbm.render.tileentity.RenderRBMKControlRod";
    private static final int MAX_ATTEMPTS = 60;

    private static boolean installed;

    private RodVisualFlatten() {
    }

    /**
     * 由 {@link ClientSetup} 在 FML init 阶段调用。NTM 有可能把 TESR 绑定放到自己的
     * init / postInit，所以这一次没找到就退化成“前 60 tick 内重试”，成功即停。
     */
    public static void install() {
        if (installed) {
            return;
        }
        if (tryInstall()) {
            installed = true;
            return;
        }
        MinecraftForge.EVENT_BUS.register(new Retry());
    }

    private static boolean tryInstall() {
        try {
            Class<?> teClass = Class.forName(ROD_TE);
            Field level = teClass.getField("level");
            Field lastLevel = teClass.getField("lastLevel");

            Map<Class<?>, TileEntitySpecialRenderer<?>> renderers = rendererTable();
            if (renderers == null) {
                return false;
            }

            int swapped = 0;
            for (Map.Entry<Class<?>, TileEntitySpecialRenderer<?>> entry : new ArrayList<>(renderers.entrySet())) {
                TileEntitySpecialRenderer<?> renderer = entry.getValue();
                if (renderer == null || !ROD_RENDERER.equals(renderer.getClass().getName())) {
                    continue;
                }
                Method render = findRender(renderer.getClass());
                if (render == null) {
                    continue;
                }
                renderers.put(entry.getKey(), new FlushRodRenderer(renderer, render, level, lastLevel));
                swapped++;
            }
            if (swapped > 0) {
                log("rod renderer flattened for " + swapped + " tile class(es)");
            }
            return swapped > 0;
        } catch (Throwable absentOrChanged) {
            // NTM 缺席或内部结构变了：放弃，保持原版表现，不刷屏。
            log("rod renderer hook skipped: " + absentOrChanged);
            return true;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<Class<?>, TileEntitySpecialRenderer<?>> rendererTable() throws Exception {
        TileEntityRendererDispatcher dispatcher = TileEntityRendererDispatcher.instance;
        if (dispatcher == null) {
            return null;
        }
        for (Field field : TileEntityRendererDispatcher.class.getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(dispatcher);
            if (value instanceof Map) {
                return (Map<Class<?>, TileEntitySpecialRenderer<?>>) value;
            }
        }
        return null;
    }

    /**
     * {@code TileEntitySpecialRenderer.render} 开发环境叫 {@code render}、生产环境是 SRG 名，
     * 所以按参数签名找，不依赖混淆名。
     */
    private static Method findRender(Class<?> rendererClass) {
        List<Method> matches = new ArrayList<>();
        for (Method method : rendererClass.getMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (p.length != 7 || !TileEntity.class.isAssignableFrom(p[0])) {
                continue;
            }
            if (p[1] != double.class || p[2] != double.class || p[3] != double.class
                    || p[4] != float.class || p[5] != int.class || p[6] != float.class) {
                continue;
            }
            matches.add(method);
        }
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static void log(String message) {
        com.hbmzzrbmk.HbmzzRbmk.logger.info("[HBMZZ-RBMK] " + message);
    }

    /** 加载顺序不对时的兜底：客户端 tick 里重试，最多 {@link #MAX_ATTEMPTS} 次。 */
    private static final class Retry {

        private int attempts;

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            if (tryInstall()) {
                installed = true;
                MinecraftForge.EVENT_BUS.unregister(this);
                return;
            }
            if (++attempts >= MAX_ATTEMPTS) {
                log("rod renderer not registered by NTM within " + MAX_ATTEMPTS + " ticks, giving up");
                MinecraftForge.EVENT_BUS.unregister(this);
            }
        }
    }
}
