package com.example.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.example.client.ExampleModClient;
import com.example.client.event.Event;
import com.example.client.event.EventListener;
import com.example.client.setting.Setting;

import net.minecraft.client.MinecraftClient;

import org.lwjgl.glfw.GLFW;

/**
 * Base class for all client modules with toggle state, keybind, and settings support.
 */
public abstract class Module {
	protected final MinecraftClient mc = MinecraftClient.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting<?>> settings = new ArrayList<>();

	private int keyCode;
	private boolean enabled;

	protected Module(String name, String description, Category category) {
		this(name, description, category, GLFW.GLFW_KEY_UNKNOWN);
	}

	protected Module(String name, String description, Category category, int defaultKeyCode) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.keyCode = defaultKeyCode;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public int getKeyCode() {
		return keyCode;
	}

	public void setKeyCode(int keyCode) {
		this.keyCode = keyCode;
	}

	public String getKeyName() {
		return formatKeyName(keyCode);
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			ExampleModClient.getEventBus().unsubscribeAll(this);
			onDisable();
		}
	}

	protected <T extends Event> void listen(Class<T> eventClass, EventListener<T> listener) {
		ExampleModClient.getEventBus().subscribe(this, eventClass, listener);
	}

	protected <T extends Setting<?>> T addSetting(T setting) {
		settings.add(setting);
		return setting;
	}

	public List<Setting<?>> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	/**
	 * Optional value displayed next to the module name in the HUD ArrayList.
	 */
	public String getSuffix() {
		return null;
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	public static String formatKeyName(int keyCode) {
		if (keyCode == GLFW.GLFW_KEY_UNKNOWN || keyCode <= 0) {
			return "NONE";
		}
		return switch (keyCode) {
			case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
			case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
			case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
			case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
			case GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
			case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
			case GLFW.GLFW_KEY_SPACE -> "SPACE";
			case GLFW.GLFW_KEY_TAB -> "TAB";
			case GLFW.GLFW_KEY_ENTER -> "ENTER";
			case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
			default -> {
				String keyName = GLFW.glfwGetKeyName(keyCode, 0);
				if (keyName != null && !keyName.isEmpty()) {
					yield keyName.toUpperCase(Locale.ROOT);
				}
				if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
					yield "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
				}
				yield "KEY_" + keyCode;
			}
		};
	}
}
