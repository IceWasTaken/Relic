package net.ice.curio.config;

import net.ice.curio.window.Window;
import net.ice.heirloom.config.ConfigBase;

public class WindowConfig extends ConfigBase {

	private static final String fileName = "windowConfig.properties";

	private static WindowConfig instance;

	private static boolean forceWayland = true;
	private static Window.Backend windowBackend = Window.Backend.SDL;

	public WindowConfig() {
		super(fileName);
	}

	@Override
	public void loadConfig() {
		forceWayland = getBoolean("forceWayland");
		windowBackend = getEnum("windowBackend", Window.Backend.class);
	}

	public static WindowConfig getInstance() {
		return instance == null ? instance = new WindowConfig() : instance;
	}

	public static boolean shouldForceWayland() {
		return forceWayland;
	}

	public static Window.Backend getWindowBackend() {
		return windowBackend;
	}
}
