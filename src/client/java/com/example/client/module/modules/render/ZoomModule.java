package com.example.client.module.modules.render;

import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.setting.BooleanSetting;
import com.example.client.setting.NumberSetting;

import org.lwjgl.glfw.GLFW;

/**
 * Smoothly zooms the camera FOV when enabled.
 */
public class ZoomModule extends Module {
	private final NumberSetting zoomFactor = addSetting(
			new NumberSetting("Factor", "Camera zoom magnification.", 4.0, 1.5, 10.0, 0.5)
	);
	private final BooleanSetting smooth = addSetting(
			new BooleanSetting("Smooth", "Smoothly interpolate FOV transitions.", true)
	);
	private final NumberSetting smoothSpeed = addSetting(
			new NumberSetting("Smooth Speed", "Speed of smooth zoom interpolation.", 10.0, 2.0, 20.0, 1.0)
	);
	private final BooleanSetting smoothCamera = addSetting(
			new BooleanSetting("Smooth Camera", "Enable cinematic camera smoothing while zoomed.", false)
	);

	private double currentFactor = 1.0;
	private long lastUpdateNanos = System.nanoTime();
	private boolean previousSmoothCamera;
	private boolean savedSmoothCamera;

	public ZoomModule() {
		super("Zoom", "Magnifies your field of view with optional smooth transitions.", Category.RENDER, GLFW.GLFW_KEY_C);
	}

	@Override
	protected void onEnable() {
		lastUpdateNanos = System.nanoTime();
		if (mc.options != null) {
			previousSmoothCamera = mc.options.smoothCameraEnabled;
			savedSmoothCamera = true;
			if (smoothCamera.isEnabled()) {
				mc.options.smoothCameraEnabled = true;
			}
		}
	}

	@Override
	protected void onDisable() {
		if (savedSmoothCamera && mc.options != null) {
			mc.options.smoothCameraEnabled = previousSmoothCamera;
			savedSmoothCamera = false;
		}
	}

	/**
	 * Updates zoom interpolation and returns the adjusted FOV.
	 */
	public float applyZoom(float baseFov) {
		long now = System.nanoTime();
		double dt = Math.max(0.0, Math.min(0.1, (now - lastUpdateNanos) / 1_000_000_000.0));
		lastUpdateNanos = now;

		if (isEnabled() && mc.options != null && smoothCamera.isEnabled()) {
			mc.options.smoothCameraEnabled = true;
		}

		double target = isEnabled() ? zoomFactor.getDoubleValue() : 1.0;
		if (!smooth.isEnabled()) {
			currentFactor = target;
		} else {
			double lerpAmount = 1.0 - Math.exp(-smoothSpeed.getDoubleValue() * dt);
			currentFactor += (target - currentFactor) * lerpAmount;
			if (Math.abs(target - currentFactor) < 0.005) {
				currentFactor = target;
			}
		}

		if (currentFactor <= 1.001) {
			return baseFov;
		}
		return (float) (baseFov / currentFactor);
	}

	@Override
	public String getSuffix() {
		return zoomFactor.getFormattedValue() + "x";
	}
}
