package com.malorianxd.breakbattle.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record SyncBattleStatePacket(UUID sessionId, int playerOneId, int playerTwoId, int phase, int ticksLeft, int scoreOne, int scoreTwo, int danceState, int roundsCompleted) {
    public static void encode(SyncBattleStatePacket p, FriendlyByteBuf b) { b.writeUUID(p.sessionId); b.writeVarInt(p.playerOneId); b.writeVarInt(p.playerTwoId); b.writeVarInt(p.phase); b.writeVarInt(p.ticksLeft); b.writeVarInt(p.scoreOne); b.writeVarInt(p.scoreTwo); b.writeVarInt(p.danceState); b.writeVarInt(p.roundsCompleted); }
    public static SyncBattleStatePacket decode(FriendlyByteBuf b) { return new SyncBattleStatePacket(b.readUUID(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt()); }
    public static void handle(SyncBattleStatePacket p, Supplier<NetworkEvent.Context> c) {
        c.get().enqueueWork(() -> {
            if (Minecraft.getInstance().player != null) BattleHudOverlay.accept(p);
        }); c.get().setPacketHandled(true);
    }
}
