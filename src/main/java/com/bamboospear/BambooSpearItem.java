package com.bamboospear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class BambooSpearItem extends Item {
	private static final int MIN_CHARGE_TICKS = 10; // giu toi thieu 0.5 giay
	private static final int COOLDOWN_TICKS = 60;   // hoi chieu lao toi: 3 giay

	public BambooSpearItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.TRIDENT; // tu the gio len nhu dinh ba
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 72000;
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if (!(entity instanceof Player player)) return false;
		if (getUseDuration(stack, entity) - timeLeft < MIN_CHARGE_TICKS) return false;

		if (player instanceof ServerPlayer serverPlayer) {
			player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
			stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
			SpearDash.start(serverPlayer);
		}
		return true;
	}
}
