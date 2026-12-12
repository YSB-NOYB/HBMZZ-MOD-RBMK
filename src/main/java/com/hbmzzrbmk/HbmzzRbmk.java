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
 *   <li><b>控制棒 level 表现</b>：让控制棒随 level 升降直接到位，去掉 NTM
 *       {@code RenderRBMKControlRod} 里按 {@code partialTicks} 做的平滑插值——
 *       即“能拔出，但没有动画”。</li>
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
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static HbmzzRbmk instance;

    public static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        logger.info("HBMZZ-RBMK preInit: rod lid textures + control rod instant-level render");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            com.hbmzzrbmk.client.ClientSetup.register();
        }
    }
}
