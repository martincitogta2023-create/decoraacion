package com.puertas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;

public class PuertaRenderer extends EntityRenderer<PuertaEntity> {
    private static final ResourceLocation TEXTURA = new ResourceLocation("puertas", "textures/entity/puerta.png");
    private static List<float[]> caras;

    public PuertaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    // Cada linea: normal (3) y 4 vertices (x y z u v)
    private static List<float[]> cargar() {
        List<float[]> lista = new ArrayList<>();
        try (BufferedReader r = Minecraft.getInstance().getResourceManager()
                .openAsReader(new ResourceLocation("puertas", "puerta/modelo.txt"))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                String[] p = linea.trim().split(" ");
                float[] f = new float[p.length];
                for (int i = 0; i < p.length; i++) f[i] = Float.parseFloat(p[i]);
                lista.add(f);
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo leer el modelo de la puerta", e);
        }
        return lista;
    }

    @Override
    public void render(PuertaEntity puerta, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int luz) {
        if (caras == null) caras = cargar();
        float abre = puerta.antes + (puerta.apertura - puerta.antes) * partial;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90F * puerta.getGiro()));
        pose.translate(0, abre * 4.8F, 0);   // sube para abrirse
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURA));
        for (float[] c : caras) {
            for (int i = 3; i < 23; i += 5) {
                vc.vertex(pose.last().pose(), c[i], c[i + 1], c[i + 2]).color(255, 255, 255, 255).uv(c[i + 3], c[i + 4])
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(luz).normal(pose.last().normal(), c[0], c[1], c[2]).endVertex();
            }
        }
        pose.popPose();
        super.render(puerta, yaw, partial, pose, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(PuertaEntity puerta) {
        return TEXTURA;
    }
}
