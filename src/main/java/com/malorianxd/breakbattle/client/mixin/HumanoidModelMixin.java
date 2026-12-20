package com.malorianxd.breakbattle.client.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow public ModelPart head;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;
    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void breakbattle$animate(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof IDanceEntity dance) || !dance.breakbattle$isDancing()) return;
        float beat = ageInTicks * 0.55f;
        switch (dance.breakbattle$danceState()) {
            case 0 -> { float bounce = Mth.sin(beat) * 0.12f; body.xRot = bounce; head.xRot = headPitch * Mth.DEG_TO_RAD + Mth.sin(beat * .5f) * .12f; rightArm.xRot = Mth.sin(beat + 1) * .35f; leftArm.xRot = Mth.sin(beat) * .35f; rightLeg.xRot = -bounce; leftLeg.xRot = -bounce; }
            case 1 -> { body.xRot = .05f; rightArm.zRot = -.8f + Mth.sin(beat) * .15f; leftArm.zRot = .8f - Mth.sin(beat) * .15f; rightLeg.xRot = Mth.sin(beat) * .8f; leftLeg.xRot = Mth.sin(beat + Mth.PI) * .8f; }
            case 2 -> { body.xRot = 1.25f; head.xRot = -.3f; rightArm.xRot = -1.5f; rightArm.zRot = -.3f; leftArm.xRot = .5f; rightLeg.xRot = Mth.cos(beat) * .7f; leftLeg.xRot = Mth.sin(beat) * .7f; }
            case 3 -> { body.xRot = 1.1f; body.zRot = .45f; head.xRot = -.5f; rightArm.xRot = -2.6f; rightArm.zRot = -.55f; leftArm.xRot = -.3f; leftLeg.xRot = -1.4f; rightLeg.xRot = .8f; rightLeg.zRot = .7f; }
        }
    }
}
