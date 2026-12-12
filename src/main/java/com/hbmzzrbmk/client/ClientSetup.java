package com.hbmzzrbmk.client;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 客户端初始化：只挂一个 tick 钩子，不注册方块/物品/模型。
 *
 * <p>贴图是资源包层面的覆盖（{@code assets/hbm/...}），不需要任何注册代码；
 * 控制棒的“无动画”靠 {@link RodAnimationKiller} 在 tick 里对齐字段。所以本
 * mod 的客户端初始化只有这一行，越少越不容易和 NTM 或其它附属打架。</p>
 */
@SideOnly(Side.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void register() {
        RodAnimationKiller.install();
    }
}
