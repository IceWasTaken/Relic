package net.iskyla.relic.core.gui;

import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.core.scene.Scene;

public class GuiContext {

	private final RelicApplication application;


	public GuiContext(RelicApplication relicApplication) {
		this.application = relicApplication;
	}

	public Scene getCurrentScene() {
		return application.getCurrentScene();
	}

	public RelicApplication getApplication() {
		return application;
	}
}
