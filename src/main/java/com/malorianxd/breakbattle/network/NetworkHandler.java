package com.malorianxd.breakbattle.network;

import com.malorianxd.breakbattle.BreakBattle;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(BreakBattle.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int id;
    private NetworkHandler() {}
    public static void init() {
        CHANNEL.registerMessage(id++, StartBattlePacket.class, StartBattlePacket::encode, StartBattlePacket::decode, StartBattlePacket::handle);
        CHANNEL.registerMessage(id++, SyncBattleStatePacket.class, SyncBattleStatePacket::encode, SyncBattleStatePacket::decode, SyncBattleStatePacket::handle);
        CHANNEL.registerMessage(id++, RhythmInputPacket.class, RhythmInputPacket::encode, RhythmInputPacket::decode, RhythmInputPacket::handle);
    }
}
