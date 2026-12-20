package com.malorianxd.breakbattle.network;

import com.malorianxd.breakbattle.battle.BattleManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record StartBattlePacket(int entityId) {
    public static void encode(StartBattlePacket packet, FriendlyByteBuf buf) { buf.writeVarInt(packet.entityId); }
    public static StartBattlePacket decode(FriendlyByteBuf buf) { return new StartBattlePacket(buf.readVarInt()); }
    public static void handle(StartBattlePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player == null || player.level.isClientSide) return;
            var target = player.level.getEntity(packet.entityId);
            if (target instanceof net.minecraft.world.entity.LivingEntity living && player.distanceToSqr(living) <= 25 && (living instanceof net.minecraft.server.level.ServerPlayer || living instanceof net.minecraft.world.entity.npc.Villager)) BattleManager.start(player, living);
        });
        ctx.setPacketHandled(true);
    }
}
