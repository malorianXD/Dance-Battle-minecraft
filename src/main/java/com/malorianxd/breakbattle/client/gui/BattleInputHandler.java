package com.malorianxd.breakbattle.client.gui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "breakbattle", value = Dist.CLIENT)
public final class BattleInputHandler {
    private BattleInputHandler() {}
    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        int key = event.getKey();
        if (key == GLFW.GLFW_KEY_A || key == GLFW.GLFW_KEY_LEFT) BattleHudOverlay.input(0);
        else if (key == GLFW.GLFW_KEY_S || key == GLFW.GLFW_KEY_DOWN) BattleHudOverlay.input(1);
        else if (key == GLFW.GLFW_KEY_W || key == GLFW.GLFW_KEY_UP) BattleHudOverlay.input(2);
        else if (key == GLFW.GLFW_KEY_D || key == GLFW.GLFW_KEY_RIGHT) BattleHudOverlay.input(3);
    }
}
