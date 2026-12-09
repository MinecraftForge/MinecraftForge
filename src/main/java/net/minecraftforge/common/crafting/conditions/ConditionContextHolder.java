/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.common.crafting.conditions;

import org.jetbrains.annotations.ApiStatus;

/**
 * Publishes the active {@link ICondition.IContext} for the duration of a registry load.
 *
 * <p>Registry load tasks run on a shared pool and each builds its own {@code DelegatingOps},
 * so the context (which reads pending/staged tag contents) cannot be passed through the
 * vanilla {@code HolderGetter.Provider} — those lookups are unbound during the load and
 * throw on access. Instead the reload entry-point publishes the context here and the load
 * task reads it when wiring up its ops.
 *
 * <p>Reloads are serialized per server, so a single volatile reference is sufficient.
 */
@ApiStatus.Internal
public final class ConditionContextHolder {
    private static volatile ICondition.IContext CONTEXT;

    private ConditionContextHolder() {
    }

    public static void set(ICondition.IContext context) {
        CONTEXT = context;
    }

    /**
     * @return the context published for the in-progress load, or {@code null} if none is active.
     */
    public static ICondition.IContext get() {
        return CONTEXT;
    }

    public static void clear() {
        CONTEXT = null;
    }
}
