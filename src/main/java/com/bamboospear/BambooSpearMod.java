package com.bamboospear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class BambooSpearMod implements ModInitializer {
	public static final String MOD_ID = "bamboospear";
	public static Item BAMBOO_SPEAR;

	@Override
	public void onInitialize() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
				Identifier.fromNamespaceAndPath(MOD_ID, "bamboo_spear"));

		// Chi so giong kiem sat: cung sat thuong, cung toc do danh.
		BAMBOO_SPEAR = Registry.register(BuiltInRegistries.ITEM, key, new BambooSpearItem(
				new Item.Properties().setId(key).sword(ToolMaterial.IRON, 3.0F, -2.4F)));

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
				.register(tab -> tab.accept(BAMBOO_SPEAR));

		ServerTickEvents.END_SERVER_TICK.register(SpearDash::tick);
	}
}
