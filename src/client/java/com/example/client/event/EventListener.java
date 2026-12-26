package com.example.client.event;

@FunctionalInterface
public interface EventListener<T extends Event> {
	void onEvent(T event);
}
