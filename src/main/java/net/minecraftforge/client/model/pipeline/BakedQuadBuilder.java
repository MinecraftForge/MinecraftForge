/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.model.pipeline;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraftforge.client.textures.UnitTextureAtlasSprite;

import java.util.Arrays;
import java.util.function.Consumer;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Vertex consumer that outputs {@linkplain BakedQuad baked quads}.
 * <p>
 * This consumer accepts data in {@link com.mojang.blaze3d.vertex.DefaultVertexFormat#BLOCK} and is not picky about
 * ordering or missing elements, but will not automatically populate missing data (color will be black, for example).
 */
public class BakedQuadBuilder implements VertexConsumer {
    private static final int MAX_VERTICES = 4;
    private final Consumer<BakedQuad> quadConsumer;

    int vertexIndex;
    private final Vector3f[] positions = new Vector3f[MAX_VERTICES];
    private final long[] uvs = new long[MAX_VERTICES];

    private int tintIndex;
    private Direction direction = Direction.DOWN;
    private TextureAtlasSprite sprite = UnitTextureAtlasSprite.INSTANCE;
    private @Nullable Direction shade;
    private int lightEmission;

    public BakedQuadBuilder(Consumer<BakedQuad> quadConsumer) {
        this.quadConsumer = quadConsumer;
        setup();
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        // The first vertex after setup()/build() stays at index 0, so setUv() and
        // friends apply to it. Later calls advance, flushing a full quad first.
        if (this.positions[vertexIndex] != null && ++vertexIndex == MAX_VERTICES)
            build();

        this.positions[vertexIndex] = new Vector3f(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.uvs[vertexIndex] = UVPair.pack(u, v);
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        //throw new IllegalStateException("Normal is not supported in BakedQuads anymore, vanilla never used this");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        //throw new IllegalStateException("Per-vertex color is not supported in BakedQuads anymore, vanilla removed the feature");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setColor(int packed) {
        //throw new IllegalStateException("Per-vertex color is not supported in BakedQuads anymore, vanilla removed the feature");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setLineWidth(float packed) {
        //throw new IllegalStateException("Normal is not supported in BakedQuads anymore, vanilla never used this");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setUv1(int u, int v) {
        //throw new IllegalStateException("UV1 is not supported in BakedQuads anymore, vanilla never used this");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setUv2(int u, int v) {
        //throw new IllegalStateException("UV2 is not supported in BakedQuads anymore, you can't bake lighting per vertex anymore");
        return this;
    }

    /** Will not actually do anything, vanilla implementations ignore if passed invalid data so we do as well */
    @Override
    public VertexConsumer setUv3(float u, float v) {
        //throw new IllegalStateException("UV2 is not supported in BakedQuads anymore, you can't bake lighting per vertex anymore");
        return this;
    }

    private void setup() {
        Arrays.fill(this.positions, null);
        Arrays.fill(this.uvs, 0);
        this.vertexIndex = 0;
    }

    public BakedQuad build() {
        BakedQuad quad = new BakedQuad(
            position(0), position(1), position(2), position(3),
            this.uvs[0],       this.uvs[1],       this.uvs[2],       this.uvs[3],
            direction,
            MaterialInfo.of(
                new Material.Baked(sprite, false),
                sprite.transparency(),
                tintIndex, shade, lightEmission
            )
        );
        setup();
        // We have a full quad, pass it to the consumer and reset
        quadConsumer.accept(quad);
        return quad;
    }

    int vertexCount() {
        int count = 0;
        for (var pos : this.positions)
            if (pos != null)
                count++;
        return count;
    }

    private Vector3f position(int index) {
        var pos = this.positions[index];
        return pos != null ? pos : new Vector3f();
    }

    public void setTintIndex(int tintIndex) {
        this.tintIndex = tintIndex;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void setSprite(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    public void setShade(@Nullable Direction shade) {
        this.shade = shade;
    }

    public void setLightEmission(int value) {
        this.lightEmission = value;
    }

    public static class Single extends BakedQuadBuilder {
        private final BakedQuad[] output;

        public Single() {
            this(new BakedQuad[1]);
        }

        private Single(BakedQuad[] output) {
            super(q -> output[0] = q);
            this.output = output;
        }

        public BakedQuad getQuad() {
            var quad = Preconditions.checkNotNull(output[0], "No quad has been emitted. Vertices in buffer: " + vertexCount());
            output[0] = null;
            return quad;
        }
    }
}
