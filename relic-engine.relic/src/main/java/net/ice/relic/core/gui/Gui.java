package net.ice.relic.core.gui;

import net.ice.relic.RelicApplication;

public interface Gui {

    void draw(float deltaTime);

    boolean input(RelicApplication relicApplication);
}
