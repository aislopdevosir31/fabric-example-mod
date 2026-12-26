package com.example.client.event;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lightweight, reflection-free publish/subscribe event bus with owner-based unsubscription.
 */
public final class EventBus {
	private final Map<Class<? extends Event>, CopyOnWriteArrayList<Subscription<?>>> listeners = new ConcurrentHashMap<>();

	public <T extends Event> void subscribe(Object owner, Class<T> eventClass, EventListener<T> listener) {
		listeners
				.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>())
				.add(new Subscription<>(owner, listener));
	}

	public <T extends Event> void unsubscribe(Class<T> eventClass, EventListener<T> listener) {
		List<Subscription<?>> list = listeners.get(eventClass);
		if (list != null) {
			list.removeIf(sub -> sub.listener == listener);
		}
	}

	public void unsubscribeAll(Object owner) {
		for (CopyOnWriteArrayList<Subscription<?>> list : listeners.values()) {
			list.removeIf(sub -> sub.owner == owner);
		}
	}

	@SuppressWarnings("unchecked")
	public <T extends Event> T post(T event) {
		List<Subscription<?>> list = listeners.get(event.getClass());
		if (list == null || list.isEmpty()) {
			return event;
		}
		for (Subscription<?> subscription : list) {
			((EventListener<T>) subscription.listener).onEvent(event);
		}
		return event;
	}

	private record Subscription<T extends Event>(Object owner, EventListener<T> listener) {
	}
}
