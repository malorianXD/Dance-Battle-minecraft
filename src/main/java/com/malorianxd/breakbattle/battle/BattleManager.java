package com.malorianxd.breakbattle.battle;

import com.malorianxd.breakbattle.network.NetworkHandler;
import com.malorianxd.breakbattle.network.SyncBattleStatePacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.PacketDistributor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class BattleManager {
    private static final Map<UUID, BattleSession> SESSIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, BattleSession> BY_PARTICIPANT = new ConcurrentHashMap<>();
    private BattleManager() {}
    public static boolean start(ServerPlayer player, LivingEntity opponent) {
        if (player == opponent || player.distanceToSqr(opponent) > 25 || !opponent.isAlive()) return false;
        if (BY_PARTICIPANT.containsKey(player.getUUID()) || (opponent instanceof ServerPlayer p && BY_PARTICIPANT.containsKey(p.getUUID()))) return false;
        place(player, opponent, 0); place(opponent, player, 4);
        BattleSession session = new BattleSession(player, opponent);
        SESSIONS.put(session.id(), session);
        BY_PARTICIPANT.put(player.getUUID(), session);
        BY_PARTICIPANT.put(opponent.getUUID(), session);
        player.level.playSound(null, player.blockPosition(), com.malorianxd.breakbattle.registry.ModSounds.BATTLE_TRACK.get(), net.minecraft.sounds.SoundSource.RECORDS, 1f, 1f);
        sync(session);
        return true;
    }
    private static void place(LivingEntity entity, LivingEntity other, double offset) {
        double x = (entity.getX() + other.getX()) / 2.0 + (offset == 0 ? -2 : 2);
        double z = (entity.getZ() + other.getZ()) / 2.0;
        entity.teleportTo(x, entity.getY(), z);
        entity.setYRot(offset == 0 ? 90 : -90);
    }
    public static void tickAll() {
        for (BattleSession session : new ArrayList<>(SESSIONS.values())) {
            session.tick();
            if (!session.isFinished()) sync(session);
        }
    }
    public static void finish(BattleSession session) {
        if (session.isFinished()) return;
        session.markFinished();
        sync(session);
        session.restore();
        SESSIONS.remove(session.id());
        BY_PARTICIPANT.remove(session.challenger().getUUID());
        BY_PARTICIPANT.remove(session.opponent().getUUID());
        ServerPlayer winner = session.scoreOne() >= session.scoreTwo() ? session.challenger() : session.opponentPlayer();
        if (winner != null && !winner.isRemoved()) {
            winner.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 20 * 60, 0));
            if (winner.level instanceof ServerLevel level) {
                FireworkRocketEntity rocket = new FireworkRocketEntity(level, winner.getX(), winner.getY() + 1, winner.getZ(), new ItemStack(Items.FIREWORK_ROCKET));
                level.addFreshEntity(rocket);
            }
        }
        if (!session.challenger().isRemoved()) session.challenger().displayClientMessage(net.minecraft.network.chat.Component.literal("Dance battle finished! Score: " + session.scoreOne() + " - " + session.scoreTwo()), true);
        if (session.opponentPlayer() != null && !session.opponentPlayer().isRemoved()) session.opponentPlayer().displayClientMessage(net.minecraft.network.chat.Component.literal("Dance battle finished! Score: " + session.scoreTwo() + " - " + session.scoreOne()), true);
    }
    public static BattleSession forEntity(LivingEntity entity) { return BY_PARTICIPANT.get(entity.getUUID()); }
    public static void rhythmInput(ServerPlayer player, int lane, long noteId, long clientTick) {
        BattleSession session = BY_PARTICIPANT.get(player.getUUID());
        if (session == null || !session.isActive(player)) return;
        // Lane sequence is deterministically derived from the round beat index. Server validates lane and timing.
        int beat = (BattleSession.ROUND_TICKS - session.ticksLeft()) / 11;
        int expectedLane = Math.floorMod(beat * 17 + 3, 4);
        if (Math.abs(noteId - beat) > 1 || !session.acceptBeat(noteId)) return;
        int difference = Math.abs(lane - expectedLane);
        if (difference != 0) { session.stumble(); sync(session); return; }
        int phase = (BattleSession.ROUND_TICKS - session.ticksLeft()) % 11;
        int deltaMs = Math.min(phase, 11 - phase) * 50;
        if (deltaMs <= 50) { session.addScore(100); session.freeze(); player.serverLevel().sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 1, player.getZ(), 8, .4, .5, .4, 1); }
        else if (deltaMs <= 120) { session.addScore(50); session.setDanceState((session.activeDanceState() + 1) % 3); }
        else { session.stumble(); }
        sync(session);
    }
    public static void sync(BattleSession session) {
        SyncBattleStatePacket packet = new SyncBattleStatePacket(session.id(), session.challenger().getId(), session.opponent().getId(), session.phase().ordinal(), session.ticksLeft(), session.scoreOne(), session.scoreTwo(), session.activeDanceState(), session.roundsCompleted());
        NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(session.challenger()::get), packet);
        if (session.opponentPlayer() != null) NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(session.opponentPlayer()::get), packet);
    }
}
