package net.ice.relic.core.rendering.interfaces;

import net.ice.heirloom.color.RGBColor;
import org.joml.Vector3f;

///Allows class to be a target of {@link net.ice.relic.core.rendering.DebugRenderer}
public interface DebugRenderable {

	RGBColor getDebugColor();
	Vector3f getDebugPos();
	Vector3f getDebugScale();

}
