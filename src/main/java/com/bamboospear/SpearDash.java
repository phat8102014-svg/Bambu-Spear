package com.bamboospear;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Cu lao toi: nguoi choi bay theo mui giao, moi sinh vat bi trung 1 lan. */
public final class SpearDash {
	private static final int DURATION_TICKS = 10; // bay 0.5 giay
	private static final double SPEED = 1.5;      // khoi moi tick (~15 khoi)
	private static final float DAMAGE = 9.0F;     // 4.5 tim

	private static final Map<UUID, Dash> ACTIVE = new HashMap<>();

	private static final class Dash {
		final Vec3 direction;
		final Set<UUID> hit = new HashSet<>();
		int ticksLeft = DURATION_TICKS;

		Dash(Vec3 direction) {
			this.direction = direction;
		}
	}

	public static void start(ServerPlayer player) {
		ACTIVE.put(player.getUUID(), new Dash(player.getLookAngle().normalize()));
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	public static void tick(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(entry -> {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null || !player.isAlive()) return true;

			Dash dash = entry.getValue();
			boolean finished = --dash.ticksLeft <= 0;

			// Tick cuoi giam toc de khong bi vang qua xa.
			player.setDeltaMovement(dash.direction.scale(finished ? 0.2 : SPEED));
			player.connection.send(new ClientboundSetEntityMotionPacket(player));
			player.resetFallDistance();

			ServerLevel level = (ServerLevel) player.level();
			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
					player.getBoundingBox().inflate(1.2),
					e -> e != player && e.isAlive())) {
				if (dash.hit.add(target.getUUID())) {
					target.hurtServer(level, level.damageSources().playerAttack(player), DAMAGE);
				}
			}
			return finished;
		});
	}
}
