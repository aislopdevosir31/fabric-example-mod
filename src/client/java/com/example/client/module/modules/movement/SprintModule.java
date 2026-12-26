package com.example.client.module.modules.movement;

import com.example.client.event.events.TickEvent;
import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.setting.BooleanSetting;

import org.lwjgl.glfw.GLFW;

/**
 * Automatically sprints while the player is moving.
 */
public class SprintModule extends Module {
	private final BooleanSetting omniSprint = addSetting(
			new BooleanSetting("Omni Sprint", "Sprint even when moving sideways or backwards.", false)
	);
	private final BooleanSetting whileSneaking = addSetting(
			new BooleanSetting("While Sneaking", "Attempt to sprint even while sneaking.", false)
	);

	public SprintModule() {
		super("Sprint", "Automatically keeps sprint active while moving.", Category.MOVEMENT, GLFW.GLFW_KEY_V);
	}

	@Override
	protected void onEnable() {
		listen(TickEvent.class, this::onTick);
	}

	private void onTick(TickEvent event) {
		if (mc.player == null || mc.player.input == null) {
			return;
		}
		if (mc.player.isUsingItem() || mc.player.horizontalCollision) {
			return;
		}
		if (!whileSneaking.isEnabled() && mc.player.isSneaking()) {
			return;
		}
		boolean canHungerSprint = mc.player.getHungerManager().getFoodLevel() > 6 || mc.player.getAbilities().allowFlying;
		if (!canHungerSprint) {
			return;
		}

		boolean movingForward = mc.player.input.movementForward > 0.0f;
		boolean movingAny = mc.player.input.movementForward != 0.0f || mc.player.input.movementSideways != 0.0f;
		if (omniSprint.isEnabled() ? movingAny : movingForward) {
			mc.player.setSprinting(true);
		}
	}

	@Override
	public String getSuffix() {
		return omniSprint.isEnabled() ? "Omni" : null;
	}
}
