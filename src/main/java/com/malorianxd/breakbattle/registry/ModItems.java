package com.malorianxd.breakbattle.registry;

import com.malorianxd.breakbattle.BreakBattle;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BreakBattle.MOD_ID);
    public static final RegistryObject<Item> BOOMBOX = ITEMS.register("boombox", BoomboxItem::new);
    private ModItems() {}
}
