package com.example.mole.client;

import com.example.mole.MoleEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class MoleModel extends EntityModel<MoleEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart frontLeft, frontRight, backLeft, backRight;

    public MoleModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.frontLeft = root.getChild("front_left");
        this.frontRight = root.getChild("front_right");
        this.backLeft = root.getChild("back_left");
        this.backRight = root.getChild("back_right");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData r = data.getRoot();

        r.addChild("body",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4, -3, -6, 8, 6, 12),
                ModelTransform.pivot(0, 18, 0));

        ModelPartData head = r.addChild("head",
                ModelPartBuilder.create().uv(0, 18).cuboid(-3, -2.5f, -5, 6, 5, 5),
                ModelTransform.pivot(0, 18, -6));
        head.addChild("snout",
                ModelPartBuilder.create().uv(24, 18).cuboid(-1.5f, -0.5f, -8, 3, 2, 3),
                ModelTransform.NONE);

        ModelPartBuilder leg = ModelPartBuilder.create().uv(40, 0).cuboid(-1.5f, 0, -1.5f, 3, 3, 3);
        r.addChild("front_left", leg, ModelTransform.pivot(4.5f, 21, -4));
        r.addChild("front_right", leg, ModelTransform.pivot(-4.5f, 21, -4));
        r.addChild("back_left", leg, ModelTransform.pivot(3.5f, 21, 4));
        r.addChild("back_right", leg, ModelTransform.pivot(-3.5f, 21, 4));

        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public void setAngles(MoleEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;

        float swing = 1.4f * limbDistance;
        this.frontLeft.pitch = MathHelper.cos(limbAngle * 0.6662f) * swing;
        this.backRight.pitch = MathHelper.cos(limbAngle * 0.6662f) * swing;
        this.frontRight.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * swing;
        this.backLeft.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * swing;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
