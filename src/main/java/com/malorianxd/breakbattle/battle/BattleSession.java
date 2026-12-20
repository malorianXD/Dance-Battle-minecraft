package com.malorianxd.breakbattle.battle;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

public final class BattleSession {
    public enum Phase { PLAYER_ONE, PLAYER_TWO, FINISHED }
    public static final int ROUND_TICKS = 20 * 15;
    private final UUID id = UUID.randomUUID();
    private final ServerPlayer challenger;
    private final LivingEntity opponent;
    private final ServerPlayer opponentPlayer;
    private final double cX1, cY1, cZ1, cX2, cY2, cZ2;
    private Phase phase = Phase.PLAYER_ONE;
    private int ticksLeft = ROUND_TICKS;
    private int roundsCompleted;
    private int activeDanceState;
    private int freezeTicks;
    private int freezeReturnState;
    private int stumbleTicks;
    private int scoreOne, scoreTwo;
    private long lastAcceptedBeat = -1;
    public boolean acceptBeat(long beat) { if (beat <= lastAcceptedBeat) return false; lastAcceptedBeat = beat; return true; }

    public BattleSession(ServerPlayer challenger, LivingEntity opponent) {
        this.challenger = challenger;
        this.opponent = opponent;
        this.opponentPlayer = opponent instanceof ServerPlayer player ? player : null;
        cX1 = challenger.getX(); cY1 = challenger.getY(); cZ1 = challenger.getZ();
        cX2 = opponent.getX(); cY2 = opponent.getY(); cZ2 = opponent.getZ();
    }
    public UUID id() { return id; }
    public ServerPlayer challenger() { return challenger; }
    public LivingEntity opponent() { return opponent; }
    public ServerPlayer opponentPlayer() { return opponentPlayer; }
    public Phase phase() { return phase; }
    public int ticksLeft() { return ticksLeft; }
    public int activeDanceState() { return activeDanceState; }
    public int scoreOne() { return scoreOne; }
    public int scoreTwo() { return scoreTwo; }
    public int roundsCompleted() { return roundsCompleted; }
    public boolean isFinished() { return phase == Phase.FINISHED; }
    public void markFinished() { phase = Phase.FINISHED; }
    public boolean isActive(LivingEntity entity) {
        return phase == Phase.PLAYER_ONE ? entity == challenger : phase == Phase.PLAYER_TWO && entity == opponent;
    }
    public boolean contains(LivingEntity entity) { return entity == challenger || entity == opponent; }
    public void setDanceState(int state) { activeDanceState = Math.floorMod(state, 4); }
    public void freeze() { freezeReturnState = activeDanceState; freezeTicks = 20; activeDanceState = 3; }
    public void stumble() { stumbleTicks = 10; activeDanceState = 0; }
    public boolean isFrozen(LivingEntity entity) { return contains(entity) && freezeTicks > 0 && entity == activeEntity(); }
    public boolean isStumbling(LivingEntity entity) { return contains(entity) && stumbleTicks > 0 && entity == activeEntity(); }
    public LivingEntity activeEntity() { return phase == Phase.PLAYER_ONE ? challenger : opponent; }
    public int activeScore() { return phase == Phase.PLAYER_ONE ? scoreOne : scoreTwo; }
    public void addScore(int score) { if (phase == Phase.PLAYER_ONE) scoreOne += score; else if (phase == Phase.PLAYER_TWO) scoreTwo += score; }
    public void tick() {
        if (phase == Phase.FINISHED) return;
        if (challenger.isRemoved() || opponent.isRemoved() || !challenger.isAlive() || !opponent.isAlive()) { BattleManager.finish(this); return; }
        lock(challenger, cX1, cY1, cZ1); lock(opponent, cX2, cY2, cZ2);
        if (challenger instanceof com.malorianxd.breakbattle.client.mixin.IDanceEntity d1) d1.breakbattle$setDance(true, phase == Phase.PLAYER_ONE ? activeDanceState : 0);
        if (opponent instanceof com.malorianxd.breakbattle.client.mixin.IDanceEntity d2) d2.breakbattle$setDance(true, phase == Phase.PLAYER_TWO ? activeDanceState : 0);
        if (freezeTicks > 0 && --freezeTicks == 0) activeDanceState = freezeReturnState;
        if (stumbleTicks > 0 && --stumbleTicks == 0) activeDanceState = 0;
        if (opponentPlayer == null && phase == Phase.PLAYER_TWO && ticksLeft % 22 == 0 && challenger.getRandom().nextFloat() < 0.70f) {
            addScore(50); activeDanceState = challenger.getRandom().nextInt(3);
        }
        if (--ticksLeft <= 0) {
            roundsCompleted++;
            if (roundsCompleted >= 4) BattleManager.finish(this);
            else {
                phase = (roundsCompleted % 2 == 0) ? Phase.PLAYER_ONE : Phase.PLAYER_TWO;
                ticksLeft = ROUND_TICKS;
                activeDanceState = 0;
                challenger.level.playSound(null, challenger.blockPosition(), com.malorianxd.breakbattle.registry.ModSounds.BATTLE_TRACK.get(), net.minecraft.sounds.SoundSource.RECORDS, 1f, 1f);
            }
        }
    }
    private void lock(LivingEntity entity, double x, double y, double z) {
        entity.setDeltaMovement(0, 0, 0);
        entity.setPos(x, y, z);
        entity.setYRot(entity == challenger ? 90f : -90f);
        entity.setYHeadRot(entity.getYRot());
        entity.setYBodyRot(entity.getYRot());
    }
    public void restore() {
        if (!challenger.isRemoved()) { challenger.setDeltaMovement(0, 0, 0); if (challenger instanceof com.malorianxd.breakbattle.client.mixin.IDanceEntity d) d.breakbattle$setDance(false, 0); }
        if (!opponent.isRemoved()) { opponent.setDeltaMovement(0, 0, 0); if (opponent instanceof com.malorianxd.breakbattle.client.mixin.IDanceEntity d) d.breakbattle$setDance(false, 0); }
    }
}
