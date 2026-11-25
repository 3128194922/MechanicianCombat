package com.mechaniciancombat.client.rig;

import com.mechaniciancombat.item.KineticSwordFpaItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** First-person full-bright rendering for the Kinetic Sword rotate effect. */
public final class KineticSwordRotateEffectItemLayer extends GeoRenderLayer<KineticSwordFpaItem> {
    private static final float U_SCALE = 64.0F / 144.0F;
    private static final float V_SCALE = 64.0F / 96.0F;

    public KineticSwordRotateEffectItemLayer(GeoItemRenderer<KineticSwordFpaItem> renderer) {
        super(renderer);
    }

    @Override
    public void renderForBone(PoseStack poseStack, KineticSwordFpaItem animatable, GeoBone bone,
                              RenderType type, MultiBufferSource bufferSource, VertexConsumer buffer,
                              float partialTick, int packedLight, int packedOverlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || bone.getCubes().isEmpty() || bone.getName() == null
                || !bone.getName().startsWith("effect_step_") || !visible(bone)) {
            return;
        }
        VertexConsumer effect = bufferSource.getBuffer(
                RenderType.entityTranslucentEmissive(KineticSwordRotateEffectLayer.TEXTURE));
        for (GeoCube cube : bone.getCubes()) {
            renderer.renderCube(poseStack, rescaleUv(cube), effect,
                    LightTexture.FULL_BRIGHT, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static boolean visible(GeoBone bone) {
        return Math.abs(bone.getScaleX()) > 1.0E-4F
                && Math.abs(bone.getScaleY()) > 1.0E-4F
                && Math.abs(bone.getScaleZ()) > 1.0E-4F;
    }

    private static GeoCube rescaleUv(GeoCube cube) {
        GeoQuad[] source = cube.quads();
        GeoQuad[] scaled = new GeoQuad[source.length];
        for (int index = 0; index < source.length; index++) {
            GeoQuad quad = source[index];
            if (quad == null) {
                continue;
            }
            GeoVertex[] vertices = quad.vertices();
            GeoVertex[] updated = new GeoVertex[vertices.length];
            for (int vertex = 0; vertex < vertices.length; vertex++) {
                updated[vertex] = vertices[vertex].withUVs(
                        vertices[vertex].texU() * U_SCALE,
                        vertices[vertex].texV() * V_SCALE);
            }
            scaled[index] = new GeoQuad(updated, quad.normal(), quad.direction());
        }
        return new GeoCube(scaled, cube.pivot(), cube.rotation(), cube.size(),
                cube.inflate(), cube.mirror());
    }
}
