/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;

public interface UpscaleFunction {
    /**
     * Upscale a given image, preferably by doubling {@param ratio} times.
     * E.g. an input image of 2x2 at ratio 3 should be doubled 3 times. The final image would be 16x16
     * In general this is used to allow mipmapping of small images at higher mip levels.
     * The only rule is that the aspect ratio must be preserved.
     * @param original original sprite
     * @param upscale upscaled, but empty, image to be written into. Output parameter.
     * @param ratio scale factor to be applied.
     */
    void process(final SpriteContents original, final NativeImage upscale, int ratio);
}
