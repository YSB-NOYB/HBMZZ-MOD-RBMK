package com.hbmzzrbmk;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Logger;

/**
 * HBMZZ-RBMK — 独立附属 mod（不并入 HBMZZ 主 mod）。
 *
 * <p>两件事：</p>
 * <ol>
 *   <li><b>棒贴图</b>：RBMK 控制棒（多色）与燃料棒（慢化同款）顶盖贴图，
 *       以资源包方式覆盖 NTM 同名贴图，覆盖全部衍生列（reasim / 慢化 / 自动）。</li>
 *   <li><b>控制棒表现</b>：<b>不动 {@code level}</b>。{@code level} 是物理量，服务端照旧以
 *       {@code speed=0.00277}/tick（约 18 秒）逼近目标；这个 mod 只在
 *       {@code RenderRBMKControlRod} 渲染的那一帧把用于位移的 {@code level}/{@code lastLevel}
 *       临时归零，于是“棒能拔、但不抬起来”。</li>
 * </ol>
 */
@Mod(
        modid = HbmzzRbmk.MODID,
        name = "HBMZZ RBMK",
        version = HbmzzRbmk.VERSION,
        acceptedMinecraftVersions = "[1.12,1.13)",
        dependencies = "required-after:hbm"
)
public class HbmzzRbmk {

    public static final String MODID = "hbmzzrbmk";
    public static final String VERSION = "1.0.1";

    @Mod.Instance(MODID)
    public static HbmzzRbmk instance;

    public static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        logger.info("HBMZZ-RBMK preInit: rod lid textures + flush rod visuals (level untouched)");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            com.hbmzzrbmk.client.ClientSetup.register();
        }
    }
}
