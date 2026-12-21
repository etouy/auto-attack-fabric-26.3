package com.tee_six.autoattack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class AutoAttack implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!client.options.keyAttack.isDown()) {
				return;
			}
			if (client.player == null) {
				return;
			}
			if (client.player.getAttackStrengthScale(0.0F) < 1.0F) {
				return;
			}
			if (client.player.isUsingItem()) {
				return;
			}
			if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.ENTITY) {
				return;
			}

			Entity target = ((EntityHitResult) client.hitResult).getEntity();
			if (!target.isAlive() || !target.isAttackable()) {
				return;
			}

			client.gameMode.attack(client.player, target);

			// 26.3: 攻击动画改由物品的 SwingAnimation 组件驱动，旧的 ServerboundSwingPacket 也已移除。
			// 这里复现原版 startAttack() 的收尾流程：本地挥手 + 发送 ServerboundPunchPacket。
			ItemStack stack = client.player.getMainHandItem();
			SwingAnimation animation = stack.getAttackAnimation();
			client.player.swing(InteractionHand.MAIN_HAND, animation, false);
			client.player.connection.send(ServerboundPunchPacket.INSTANCE);
		});
	}
}
