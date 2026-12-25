package mc.warden.client.gui.core;

public enum SlotRole {
	HIDDEN,
	BUTTON,
	DISPLAY,
	INPUT,
	UTILITY;

	public boolean isVisible() {
		return this != HIDDEN;
	}

	public boolean allowsItemPickup() {
		return this == INPUT;
	}

	public boolean blocksCursorGrab() {
		return this == BUTTON || this == DISPLAY || this == UTILITY;
	}

	public boolean isClickable() {
		return this == BUTTON || this == INPUT || this == UTILITY;
	}
}
