package net.iskyla.relic.core.gui;

import net.iskyla.relic.RelicApplication;

public interface Gui {

    void draw(float deltaTime);

    boolean input(RelicApplication relicApplication);
}
