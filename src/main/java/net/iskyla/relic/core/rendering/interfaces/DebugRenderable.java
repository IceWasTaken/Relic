package net.iskyla.relic.core.rendering.interfaces;

import net.iskyla.heirloom.color.RGBColor;
import org.joml.Vector3f;

///Allows class to be a target of {@link net.iskyla.relic.core.rendering.DebugRenderer}
public interface DebugRenderable {

	RGBColor getDebugColor();
	Vector3f getDebugPos();
	Vector3f getDebugScale();

}
