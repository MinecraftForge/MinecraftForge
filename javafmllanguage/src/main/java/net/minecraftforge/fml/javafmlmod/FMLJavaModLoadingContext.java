/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.fml.javafmlmod;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModLoadingContext;

/**
 * Use the context provided by your language loader in your mod's constructor
 */
public class FMLJavaModLoadingContext extends ModLoadingContext {
    private final FMLModContainer container;

    FMLJavaModLoadingContext(FMLModContainer container) {
        super(container);
        this.container = container;
    }

    /**
     * @return The mod's event bus group, to allow subscription to Mod specific events
     */
    public BusGroup getModBusGroup() {
        return container.getModBusGroup();
    }

    /**
     * @return {@link FMLModContainer} by default.
     */
    @Override
    public FMLModContainer getContainer() {
        return container;
    }
}
