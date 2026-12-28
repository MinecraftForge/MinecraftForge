/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.debug.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.client.model.pipeline.BakedQuadBuilder;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTest;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.test.BaseTestMod;
import org.joml.Vector3f;

import java.util.ArrayList;

@GameTestNamespace("forge")
@Mod(BakedQuadBuilderTest.MODID)
public class BakedQuadBuilderTest extends BaseTestMod {
    public static final String MODID = "baked_quad_builder";

    public BakedQuadBuilderTest(FMLJavaModLoadingContext context) {
        super(context, false, false);
    }

    /** ObjModel builds every face this way, with one builder for the whole model. */
    @GameTest
    public static void single_can_be_reused(GameTestHelper helper) {
        var builder = new BakedQuadBuilder.Single();
        for (int first = 0; first < 8; first += 4) {
            addVertices(builder, first, 4);
            builder.build();
            assertQuad(helper, builder.getQuad(), first);
        }
        helper.succeed();
    }

    /** The first vertex after a full quad has to flush that quad and start the next one. */
    @GameTest
    public static void full_quads_are_flushed(GameTestHelper helper) {
        var quads = new ArrayList<BakedQuad>();
        addVertices(new BakedQuadBuilder(quads::add), 0, 9);
        helper.assertValueEqual(quads.size(), 2, "quad count");
        assertQuad(helper, quads.get(0), 0);
        assertQuad(helper, quads.get(1), 4);
        helper.succeed();
    }

    /** setUv before the first addVertex was tolerated before, and must stay that way. */
    @GameTest
    public static void uv_can_be_set_before_first_vertex(GameTestHelper helper) {
        var builder = new BakedQuadBuilder.Single();
        builder.setUv(7, 14);
        builder.addVertex(0, 0, 0);
        addVertices(builder, 1, 3);
        builder.build();
        var quad = builder.getQuad();
        helper.assertValueEqual(quad.packedUV(0), UVPair.pack(7, 14), "uv set before first vertex");
        for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++)
            helper.assertValueEqual(quad.position(i), new Vector3f(i, i * 10, i * 100), "position of vertex " + i);
        helper.succeed();
    }

    private static void addVertices(VertexConsumer consumer, int first, int count) {
        for (int i = first; i < first + count; i++)
            consumer.addVertex(i, i * 10, i * 100).setUv(i, i * 2);
    }

    private static void assertQuad(GameTestHelper helper, BakedQuad quad, int first) {
        for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            int id = first + i;
            helper.assertValueEqual(quad.position(i), new Vector3f(id, id * 10, id * 100), "position of vertex " + id);
            helper.assertValueEqual(quad.packedUV(i), UVPair.pack(id, id * 2), "uv of vertex " + id);
        }
    }
}
