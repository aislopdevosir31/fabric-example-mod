package com.example.client.setting;

/**
 * Toggleable boolean setting for modules.
 */
public class BooleanSetting extends Setting<Boolean> {
	public BooleanSetting(String name, String description, boolean defaultValue) {
		super(name, description, defaultValue);
	}

	public boolean isEnabled() {
		return Boolean.TRUE.equals(value);
	}

	public void toggle() {
		setValue(!isEnabled());
	}
}
