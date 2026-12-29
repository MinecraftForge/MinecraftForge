/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.debug.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.test.BaseTestMod;

import java.util.ArrayList;

@Mod(QuadBakingVertexConsumerTest.MODID)
@GameTestHolder("forge." + QuadBakingVertexConsumerTest.MODID)
public class QuadBakingVertexConsumerTest extends BaseTestMod
{
    public static final String MODID = "baked_quad_builder";

    public QuadBakingVertexConsumerTest(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext context)
    {
        super(context);
    }

    @GameTest(template = "forge:empty3x3x3")
    public static void buffered_can_be_reused(GameTestHelper helper)
    {
        var consumer = new QuadBakingVertexConsumer.Buffered();
        for (int first = 0; first < 8; first += 4)
        {
            addVertices(consumer, first, 4);
            consumer.build();
            assertQuad(helper, consumer.getQuad(), first);
        }
        helper.succeed();
    }

    @GameTest(template = "forge:empty3x3x3")
    public static void full_quads_are_flushed(GameTestHelper helper)
    {
        var quads = new ArrayList<BakedQuad>();
        addVertices(new QuadBakingVertexConsumer(quads::add), 0, 9);
        helper.assertValueEqual(quads.size(), 2, "quad count");
        assertQuad(helper, quads.get(0), 0);
        assertQuad(helper, quads.get(1), 4);
        helper.succeed();
    }

    @GameTest(template = "forge:empty3x3x3")
    public static void uv_can_be_set_before_first_vertex(GameTestHelper helper)
    {
        var consumer = new QuadBakingVertexConsumer.Buffered();
        consumer.setUv(7, 14);
        consumer.addVertex(0, 0, 0);
        addVertices(consumer, 1, 3);
        consumer.build();
        var quad = consumer.getQuad();
        helper.assertValueEqual(vertexU(quad, 0), Float.floatToRawIntBits(7), "u set before first vertex");
        helper.assertValueEqual(vertexV(quad, 0), Float.floatToRawIntBits(14), "v set before first vertex");
        assertPositions(helper, quad, 0);
        helper.succeed();
    }

    private static void addVertices(VertexConsumer consumer, int first, int count)
    {
        for (int i = first; i < first + count; i++)
            consumer.addVertex(i, i * 10, i * 100).setUv(i, i * 2);
    }

    private static void assertQuad(GameTestHelper helper, BakedQuad quad, int first)
    {
        assertPositions(helper, quad, first);
        for (int i = 0; i < 4; i++)
        {
            int id = first + i;
            helper.assertValueEqual(vertexU(quad, i), Float.floatToRawIntBits(id), "u of vertex " + id);
            helper.assertValueEqual(vertexV(quad, i), Float.floatToRawIntBits(id * 2), "v of vertex " + id);
        }
    }

    private static void assertPositions(GameTestHelper helper, BakedQuad quad, int first)
    {
        int[] data = quad.getVertices();
        for (int i = 0; i < 4; i++)
        {
            int id = first + i;
            int base = i * IQuadTransformer.STRIDE;
            helper.assertValueEqual(data[base + IQuadTransformer.POSITION], Float.floatToRawIntBits(id), "x of vertex " + id);
            helper.assertValueEqual(data[base + IQuadTransformer.POSITION + 1], Float.floatToRawIntBits(id * 10), "y of vertex " + id);
            helper.assertValueEqual(data[base + IQuadTransformer.POSITION + 2], Float.floatToRawIntBits(id * 100), "z of vertex " + id);
        }
    }

    private static int vertexU(BakedQuad quad, int index)
    {
        return quad.getVertices()[index * IQuadTransformer.STRIDE + IQuadTransformer.UV0];
    }

    private static int vertexV(BakedQuad quad, int index)
    {
        return quad.getVertices()[index * IQuadTransformer.STRIDE + IQuadTransformer.UV0 + 1];
    }
}
