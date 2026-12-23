package com.hbmzzrbmk.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

/**
 * Forge 1.12.2 coremod entry for HBMZZ-RBMK.
 *
 * <p>Two load-time patches, both cosmetic - the thickness of the RBMK lid:</p>
 * <ul>
 *   <li>{@link StaticLidTransformer} thickens the lid baked into NTM's column model
 *       (a 0.25-high plate on every column top) into a full 1x1x1 block.</li>
 *   <li>{@link FlyingLidTransformer} thickens the flying lid plate drawn by the
 *       main HBMZZ mod's entity renderer, so the two match.</li>
 * </ul>
 *
 * <p>Neither patch touches gameplay: rod jump (Cursed Edition's leafia$damage),
 * the surge/launch sequence, and lid metadata are all left byte-for-byte alone.
 * Only the two float constants that size the lid's geometry are changed.</p>
 *
 * <p>SortingIndex 2000 so these run before NTM/HBMZZ register their models.
 * Missing classes or a changed constant degrade to the original thin lid.</p>
 */
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(2000)
public class LidCoreMod implements IFMLLoadingPlugin {

    @Override
    public String[] getASMTransformerClass() {
        return new String[]{
                StaticLidTransformer.class.getName(),
                FlyingLidTransformer.class.getName()
        };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
