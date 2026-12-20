package com.malorianxd.breakbattle;

import com.malorianxd.breakbattle.battle.BattleManager;
import com.malorianxd.breakbattle.network.NetworkHandler;
import com.malorianxd.breakbattle.registry.ModItems;
import com.malorianxd.breakbattle.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;

@Mod(BreakBattle.MOD_ID)
public class BreakBattle {
    public static final String MOD_ID = "breakbattle";

    public BreakBattle() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        NetworkHandler.init();
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof LivingEntity target) || !(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = event.getItemStack();
        if (!held.is(ModItems.BOOMBOX.get())) return;
        if (target instanceof ServerPlayer || target instanceof net.minecraft.world.entity.npc.Villager) {
            if (BattleManager.start(player, target)) {
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                event.setCanceled(true);
                event.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) BattleManager.tickAll();
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        com.malorianxd.breakbattle.command.DanceCommand.register(event.getDispatcher());
    }
}
