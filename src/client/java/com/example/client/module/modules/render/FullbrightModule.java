package com.example.client.module.modules.render;

import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.setting.NumberSetting;

import org.lwjgl.glfw.GLFW;

/**
 * Overrides effective lightmap gamma so dark areas render brightly.
 */
public class FullbrightModule extends Module {
	private final NumberSetting brightness = addSetting(
			new NumberSetting("Brightness", "Target gamma value while Fullbright is active.", 15.0, 1.0, 15.0, 0.5)
	);

	public FullbrightModule() {
		super("Fullbright", "Lights up caves and dark areas by boosting gamma.", Category.RENDER, GLFW.GLFW_KEY_B);
	}

	public double getBrightness() {
		return brightness.getDoubleValue();
	}

	@Override
	public String getSuffix() {
		return brightness.getFormattedValue();
	}
}
