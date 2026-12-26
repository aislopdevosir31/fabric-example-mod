package com.example.client.event;

/**
 * Base class for all client events posted through {@link EventBus}.
 */
public abstract class Event {
	private boolean cancelled;

	public boolean isCancelled() {
		return cancelled;
	}

	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	public void cancel() {
		this.cancelled = true;
	}
}
