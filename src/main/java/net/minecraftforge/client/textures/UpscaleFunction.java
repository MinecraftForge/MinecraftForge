/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;

public interface UpscaleFunction {
    /**
     * Upscale a given image to {@param ratio} - 1 times its size
     * An image of N x M will now be N * (2 ^ ratio-1) x M * (2 ^ ratio-1)
     * E.g. a 2x2 image at ratio 4 will be upscaled to 16x16
     * Aspect ratio is preserved.
     * @param original original sprite
     * @param upscale upscaled, but empty, image to be written into. Output parameter.
     * @param ratio scale factor that has been applied, necessary for some upscaling algorithms.
     */
    void process(final SpriteContents original, final NativeImage upscale, int ratio);
}
