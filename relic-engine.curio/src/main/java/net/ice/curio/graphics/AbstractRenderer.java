package net.ice.curio.graphics;

import net.ice.curio.Curio;
import net.ice.heirloom.math.Extent2D;
import org.joml.Vector2i;

public abstract class AbstractRenderer {

	protected final GraphicsContext context;
	protected final Curio curio;

	public abstract void init();
	public abstract void render(float deltaTime);
	public abstract void destroy();

	public abstract void resizeWindow(Vector2i size);
	public abstract void resizeFramebuffer(Extent2D size);

	public AbstractRenderer(Curio curio) {
		this.curio = curio;
		this.context = curio.getGraphicsContext();
	}
}
