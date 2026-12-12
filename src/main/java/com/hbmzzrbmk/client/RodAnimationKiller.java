package com.hbmzzrbmk.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 控制棒“能拔出、但没有动画”。
 *
 * <p>NTM 的控制棒有两层“动画”：</p>
 * <ol>
 *   <li><b>机械滑动</b>：{@code TileEntityRBMKControl.update()} 里
 *       {@code level} 以 {@code speed=0.00277}/tick 慢慢逼近 {@code targetLevel}，
 *       注释写“约 18 秒完全插入”。这是玩家真正盯着看的那段“拔插动画”。</li>
 *   <li><b>渲染插值</b>：{@code RenderRBMKControlRod} 用
 *       {@code lastLevel + (level-lastLevel)*partialTicks} 把 20Hz 的 level
 *       平滑成 60fps 的滑动。</li>
 * </ol>
 *
 * <p>“可以拔出但是没有动画”= 两层都去掉：直接把 {@code level} 钉到
 * {@code targetLevel}（瞬间到位），并把 {@code lastLevel} 也钉到 {@code level}
 * （插值项恒为 0，渲染不再平滑过渡）。这样设一次深度，棒立刻出现在那个深度，
 * 中间没有任何滑过去的过程。</p>
 *
 * <p>两侧都做：只在客户端改会造成“画面已到位、服务端还在慢慢算”的脱节，反应堆
 * 读数与视觉对不上。字段 {@code level} / {@code lastLevel} / {@code targetLevel}
 * 在 NTM 里都是 public，反射直接读写；NTM 缺席时静默跳过。</p>
 */
public final class RodAnimationKiller {

    /** NTM 控制棒基类；手动 / 自动 / 慢化 / reasim 都继承它。 */
    private static Class<?> controlClass;
    private static Field fieldLevel;
    private static Field fieldLastLevel;
    private static Field fieldTargetLevel;
    private static boolean resolved;
    private static boolean broken;

    private RodAnimationKiller() {
    }

    public static void install() {
        MinecraftForge.EVENT_BUS.register(new RodAnimationKiller());
    }

    private static void resolve() {
        if (resolved || broken) {
            return;
        }
        resolved = true;
        try {
            controlClass = Class.forName("com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl");
            fieldLevel = controlClass.getField("level");
            fieldLastLevel = controlClass.getField("lastLevel");
            fieldTargetLevel = controlClass.getField("targetLevel");
        } catch (Throwable absent) {
            broken = true;
            controlClass = null;
        }
    }

    /** 客户端每 tick 末尾：把画面侧的控制棒拉直到目标深度。 */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        resolve();
        if (controlClass == null) {
            return;
        }
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        if (mc.world != null) {
            snap(mc.world.loadedTileEntityList);
        }
    }

    /** 服务端每 tick：同样拉直，保证物理读数和画面一致。 */
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world == null || event.world.isRemote) {
            return;
        }
        resolve();
        if (controlClass == null) {
            return;
        }
        snap(event.world.loadedTileEntityList);
    }

    private static void snap(List<net.minecraft.tileentity.TileEntity> tiles) {
        if (tiles == null || tiles.isEmpty()) {
            return;
        }
        for (int i = 0; i < tiles.size(); i++) {
            net.minecraft.tileentity.TileEntity te = tiles.get(i);
            if (te == null || !controlClass.isInstance(te)) {
                continue;
            }
            try {
                double target = fieldTargetLevel.getDouble(te);
                // level 直接等于目标深度：没有 18 秒滑动。
                fieldLevel.setDouble(te, target);
                // lastLevel 也等于 level：渲染插值项为 0，没有平滑过渡。
                fieldLastLevel.setDouble(te, target);
            } catch (Throwable ignored) {
                // 单个 tile 失败不影响其余；下一 tick 再试。
            }
        }
    }
}
