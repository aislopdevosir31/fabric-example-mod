package com.example.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.client.module.modules.movement.SprintModule;
import com.example.client.module.modules.render.FullbrightModule;
import com.example.client.module.modules.render.HudModule;
import com.example.client.module.modules.render.ZoomModule;

import org.lwjgl.glfw.GLFW;

/**
 * Central registry and lifecycle manager for all client modules.
 */
public final class ModuleManager {
	private final List<Module> modules = new ArrayList<>();
	private final Map<Class<? extends Module>, Module> byClass = new LinkedHashMap<>();

	public void init() {
		register(new FullbrightModule());
		register(new ZoomModule());
		register(new HudModule());
		register(new SprintModule());
	}

	public void register(Module module) {
		modules.add(module);
		byClass.put(module.getClass(), module);
	}

	public List<Module> getModules() {
		return Collections.unmodifiableList(modules);
	}

	public List<Module> getModulesByCategory(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getEnabledModules() {
		List<Module> result = new ArrayList<>();
		for (Module module : modules) {
			if (module.isEnabled()) {
				result.add(module);
			}
		}
		return result;
	}

	@SuppressWarnings("unchecked")
	public <T extends Module> T getModule(Class<T> moduleClass) {
		return (T) byClass.get(moduleClass);
	}

	public Module getModuleByName(String name) {
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase(name)) {
				return module;
			}
		}
		return null;
	}

	public void handleKeyPress(int keyCode) {
		if (keyCode == GLFW.GLFW_KEY_UNKNOWN) {
			return;
		}
		for (Module module : modules) {
			if (module.getKeyCode() == keyCode) {
				module.toggle();
			}
		}
	}
}
