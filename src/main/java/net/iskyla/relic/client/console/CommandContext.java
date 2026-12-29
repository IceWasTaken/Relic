package net.iskyla.relic.client.console;

import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.core.scene.Scene;

public class CommandContext {

    private final RelicApplication relicApplication;

    public CommandContext(RelicApplication relicApplication) {
        this.relicApplication = relicApplication;
    }

    public Scene getCurrentScene() {
        return relicApplication.getCurrentScene();
    }
}
