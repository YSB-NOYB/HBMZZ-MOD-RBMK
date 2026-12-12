package com.hbmzzrbmk.client;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 包住 NTM 原版 {@code RenderRBMKControlRod}，把“棒子抬起来”的那段位移吃掉。
 *
 * <p>NTM 的渲染只有一句位移：</p>
 * <pre>
 * double lvl = lastLevel + (level - lastLevel) * partialTicks;
 * GlStateManager.translate(0, lvl, 0);
 * GroupHandle("Lid").render();
 * </pre>
 *
 * <p>也就是说画面上的升降完全由 {@code level} 决定，没有第二套动画。想“棒子不抬”，
 * 只能在渲染这一帧里把 {@code level} / {@code lastLevel} 临时归零：模型留在最底下的闭合
 * 位置，画完立刻把原值写回去。{@code level} 本身一个字节都不动，服务端照旧按
 * {@code speed=0.00277}/tick（约 18 秒）走，反应堆读数和物理完全保持原样。</p>
 */
@SideOnly(Side.CLIENT)
public final class FlushRodRenderer extends TileEntitySpecialRenderer<TileEntity> {

    private final TileEntitySpecialRenderer<?> original;
    private final Method originalRender;
    private final Field fieldLevel;
    private final Field fieldLastLevel;

    FlushRodRenderer(TileEntitySpecialRenderer<?> original, Method originalRender,
                     Field fieldLevel, Field fieldLastLevel) {
        this.original = original;
        this.originalRender = originalRender;
        this.fieldLevel = fieldLevel;
        this.fieldLastLevel = fieldLastLevel;
    }

    @Override
    public void render(TileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        double level = 0.0D;
        double lastLevel = 0.0D;
        boolean saved = false;
        try {
            level = fieldLevel.getDouble(te);
            lastLevel = fieldLastLevel.getDouble(te);
            saved = true;
            // 只影响这一帧的模型位移；level 作为物理量照常演进。
            fieldLevel.setDouble(te, 0.0D);
            fieldLastLevel.setDouble(te, 0.0D);
            originalRender.invoke(original, te, x, y, z, partialTicks, destroyStage, alpha);
        } catch (Throwable ignored) {
            // 渲染层任何异常都不能往上游抛，最差就是退回原版表现。
        } finally {
            if (saved) {
                try {
                    fieldLevel.setDouble(te, level);
                    fieldLastLevel.setDouble(te, lastLevel);
                } catch (Throwable ignored) {
                    // 写不回去也只是下一 tick 被 NTM 自己覆盖，不影响存档。
                }
            }
        }
    }
}
