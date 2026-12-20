package com.malorianxd.breakbattle.network;

import com.malorianxd.breakbattle.battle.BattleManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record RhythmInputPacket(int lane, long noteId, long clientTick) {
    public static void encode(RhythmInputPacket p, FriendlyByteBuf b) { b.writeByte(p.lane); b.writeLong(p.noteId); b.writeLong(p.clientTick); }
    public static RhythmInputPacket decode(FriendlyByteBuf b) { return new RhythmInputPacket(b.readUnsignedByte(), b.readLong(), b.readLong()); }
    public static void handle(RhythmInputPacket p, Supplier<NetworkEvent.Context> c) {
        var ctx = c.get(); ctx.enqueueWork(() -> { if (ctx.getSender() != null && p.lane >= 0 && p.lane < 4) BattleManager.rhythmInput(ctx.getSender(), p.lane, p.noteId, p.clientTick); }); ctx.setPacketHandled(true);
    }
}
