/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.fml;

import org.jetbrains.annotations.ApiStatus;

/**
 * Tracks the "active" mod container for the current thread while Forge performs per-mod work.
 *
 * <p>Temporary: only exists while we re-work Forge internals to not rely on a thread-local active mod.</p>
 */
@ApiStatus.Internal
public final class ActiveModContainer {
    private static final ThreadLocal<ModContainer> ACTIVE = new ThreadLocal<>();
    private static ModContainer minecraft; // lazily cached

    private ActiveModContainer() {}

    public static void set(final ModContainer container) {
        if (container == null)
            ACTIVE.remove();
        else
            ACTIVE.set(container);
    }

    /**
     * Returns the namespace of the active mod, or {@code "minecraft"} when none is active.
     * <p>Unlike {@link #get()}, this never requires a registered minecraft mod and will not throw.</p>
     */
    public static String getNamespace() {
        final ModContainer container = ACTIVE.get();
        return container == null ? "minecraft" : container.getNamespace();
    }

    public static ModContainer get() {
        final ModContainer container = ACTIVE.get();
        if (container != null)
            return container;
        if (minecraft == null)
            minecraft = ModList.getModContainerById("minecraft").orElseThrow(() -> new RuntimeException("Where is minecraft???!"));
        return minecraft;
    }
}
