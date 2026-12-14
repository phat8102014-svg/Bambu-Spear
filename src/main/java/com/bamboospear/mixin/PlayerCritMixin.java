package com.bamboospear.mixin;

import com.bamboospear.BambooSpearMod;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Don crit cua Bamboo Spear co 40% duoc nhan doi (1.5x thanh 3x). */
@Mixin(Player.class)
public abstract class PlayerCritMixin {
	@ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5F))
	private float bamboospear$doubleCrit(float multiplier) {
		Player player = (Player) (Object) this;
		if (player.getMainHandItem().is(BambooSpearMod.BAMBOO_SPEAR)
				&& player.getRandom().nextFloat() < 0.4F) {
			return multiplier * 2.0F;
		}
		return multiplier;
	}
}
