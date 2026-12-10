/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.extensions;

public interface IForgeGpuTexture {
    default boolean isStencilEnabled() {
        return false;
    }

    /**
     * Returns the raw OpenGL texture ID for this texture, if available.
     * Only meaningful for GL-backed textures (e.g. {@code GlTexture}).
     */
    default int glId() {
        throw new UnsupportedOperationException("Not a GL-backed texture");
    }
}
