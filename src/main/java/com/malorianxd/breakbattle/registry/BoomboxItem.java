package com.malorianxd.breakbattle.registry;

import com.malorianxd.breakbattle.battle.BattleManager;
import com.malorianxd.breakbattle.network.NetworkHandler;
import com.malorianxd.breakbattle.network.StartBattlePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PacketDistributor;

public class BoomboxItem extends Item {
    public BoomboxItem() { super(new Item.Properties().stacksTo(1).durability(128)); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5), e -> e != player && e.isAlive() && (e instanceof Player || e instanceof net.minecraft.world.entity.npc.Villager)).stream().min((a,b) -> Double.compare(player.distanceToSqr(a), player.distanceToSqr(b))).orElse(null);
        if (target != null && player instanceof ServerPlayer serverPlayer) {
            if (BattleManager.start(serverPlayer, target)) {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                return InteractionResultHolder.consume(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }
}
