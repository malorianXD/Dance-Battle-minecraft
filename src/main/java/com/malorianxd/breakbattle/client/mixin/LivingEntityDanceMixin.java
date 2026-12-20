package com.malorianxd.breakbattle.client.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDanceMixin implements IDanceEntity {
    @Unique private static final EntityDataAccessor<Boolean> BREAKBATTLE_DANCING = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BOOLEAN);
    @Unique private static final EntityDataAccessor<Integer> BREAKBATTLE_STATE = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);
    @Shadow public abstract SynchedEntityData getEntityData();
    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void breakbattle$defineData(CallbackInfo ci) {
        getEntityData().define(BREAKBATTLE_DANCING, false);
        getEntityData().define(BREAKBATTLE_STATE, 0);
    }
    @Override public boolean breakbattle$isDancing() { return getEntityData().get(BREAKBATTLE_DANCING); }
    @Override public int breakbattle$danceState() { return getEntityData().get(BREAKBATTLE_STATE); }
    @Override public void breakbattle$setDance(boolean dancing, int state) { getEntityData().set(BREAKBATTLE_DANCING, dancing); getEntityData().set(BREAKBATTLE_STATE, Math.floorMod(state, 4)); }
}
