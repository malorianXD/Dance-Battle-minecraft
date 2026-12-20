package com.malorianxd.breakbattle.client.gui;

import com.malorianxd.breakbattle.BreakBattle;
import com.malorianxd.breakbattle.network.NetworkHandler;
import com.malorianxd.breakbattle.network.RhythmInputPacket;
import com.malorianxd.breakbattle.network.SyncBattleStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.vertex.PoseStack;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = BreakBattle.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public final class BattleHudOverlay implements IGuiOverlay {
    private static volatile SyncBattleStatePacket state;
    private static final int[] KEYS = {GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_D};
    private static final String[] ARROWS = {"←", "↓", "↑", "→"};
    private BattleHudOverlay() {}
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) { event.registerAboveAll("breakbattle", new BattleHudOverlay()); }
    public static void accept(SyncBattleStatePacket packet) { state = packet.phase() > 1 ? null : packet; }
    public static void clear() { state = null; }
    @Override public void render(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        SyncBattleStatePacket s = state;
        Minecraft mc = Minecraft.getInstance();
        if (s == null || mc.player == null) return;
        boolean active = mc.player.getId() == (s.phase() == 0 ? s.playerOneId() : s.playerTwoId());
        if (!active || s.phase() > 1) return;
        int center = width / 2;
        GuiComponent.fill(pose, center - 126, 10, center + 126, 70, 0xBB11151C);
        gui.getFont().draw(pose, Component.literal("BREAK BATTLE  •  ROUND " + (s.roundsCompleted() / 2 + 1) + "  •  " + ((s.ticksLeft() + 19) / 20) + "s"), center - 116, 16, 0xFFFFD166);
        gui.getFont().draw(pose, Component.literal("YOU " + (s.phase() == 0 ? s.scoreOne() : s.scoreTwo()) + "     VS     " + (s.phase() == 0 ? s.scoreTwo() : s.scoreOne())), center - 116, 30, 0xFFFFFFFF);
        int beat = (300 - s.ticksLeft()) / 11;
        int elapsed = (300 - s.ticksLeft()) % 11;
        for (int i = 0; i < 4; i++) {
            int x = center - 82 + i * 44;
            GuiComponent.fill(pose, x - 19, 52, x + 19, 68, 0xFF343A46);
            gui.getFont().draw(pose, Component.literal(ARROWS[i]), x - 4, 54, 0xFFFFFFFF);
            int lane = Math.floorMod(beat * 17 + 3, 4);
            int y = 42 + Math.floorMod(i * 37 - elapsed * 8 + 132, 44);
            if (lane == i) GuiComponent.fill(pose, x - 7, y, x + 7, y + 6, 0xFFFFD166);
        }
        gui.getFont().draw(pose, Component.literal("A / S / W / D"), center + 58, 55, 0xFFAAAAAA);
    }
    public static void input(int lane) {
        SyncBattleStatePacket s = state;
        Minecraft mc = Minecraft.getInstance();
        if (s == null || mc.player == null) return;
        int activeId = s.phase() == 0 ? s.playerOneId() : s.playerTwoId();
        if (mc.player.getId() != activeId) return;
        long beat = (300L - s.ticksLeft()) / 11L;
        NetworkHandler.CHANNEL.sendToServer(new RhythmInputPacket(lane, beat, mc.player.tickCount));
    }
}
