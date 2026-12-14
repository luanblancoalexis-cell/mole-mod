package com.example.mole.client;

import com.example.mole.MoleEntity;
import com.example.mole.MoleMod;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class MoleRenderer extends MobEntityRenderer<MoleEntity, MoleModel> {
    private static final Identifier TEXTURE = Identifier.of(MoleMod.MOD_ID, "textures/entity/mole.png");

    public MoleRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MoleModel(ctx.getPart(MoleClient.MODEL_LAYER)), 0.4f);
    }

    @Override
    public Identifier getTexture(MoleEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(MoleEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        if (entity.isBurrowed()) {
            return; // escondido: solo se ven las particulas de tierra
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
