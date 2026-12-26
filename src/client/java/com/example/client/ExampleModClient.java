package com.example.client;

import com.example.ExampleMod;
import com.example.client.event.EventBus;
import com.example.client.event.events.TickEvent;
import com.example.client.module.ModuleManager;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Client entrypoint initializing the event bus, module manager, and tick dispatch.
 */
public class ExampleModClient implements ClientModInitializer {
	private static EventBus eventBus;
	private static ModuleManager moduleManager;

	@Override
	public void onInitializeClient() {
		eventBus = new EventBus();
		moduleManager = new ModuleManager();
		moduleManager.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> eventBus.post(new TickEvent()));
		ExampleMod.LOGGER.info("FabricClient 1.21.4 initialized with {} modules.", moduleManager.getModules().size());
	}

	public static EventBus getEventBus() {
		return eventBus;
	}

	public static ModuleManager getModuleManager() {
		return moduleManager;
	}
}