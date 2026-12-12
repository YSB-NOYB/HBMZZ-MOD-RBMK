package com.hbmzzrbmk.client;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 客户端初始化：只做一件事——把 NTM 控制棒的渲染器包一层。
 *
 * <p>贴图是资源包层面的覆盖（{@code assets/hbm/...}），不需要任何注册代码；
 * 控制棒的“只拔不抬”靠 {@link RodVisualFlatten} 在渲染入口把位移归零。不碰
 * {@code level}、不挂 tick 钩子，服务端行为与安装前完全一致。</p>
 */
@SideOnly(Side.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void register() {
        RodVisualFlatten.install();
    }
}
