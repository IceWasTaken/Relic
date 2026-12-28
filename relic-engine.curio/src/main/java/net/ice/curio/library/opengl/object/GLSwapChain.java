package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.Semaphore;
import net.ice.curio.graphics.SwapChain;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.library.opengl.OpenGLContext;
import net.ice.heirloom.math.Extent2D;
import org.joml.Vector2i;

public class GLSwapChain extends SwapChain {

	private final OpenGLContext context;
	private Extent2D size;

	public GLSwapChain(OpenGLContext context, boolean vsync) {
		this.context = context;

		this.size = context.getWindow().getFramebufferSize();
		if(context.getWindow().getFramebufferSize().width() == 0 || context.getWindow().getFramebufferSize().height() == 0) {
			this.size = new Extent2D(1280, 720);
		}
	}

	@Override
	public Extent2D getSize() {
		return size;
	}

	@Override
	public boolean presentImage(Queue presentationQueue, Semaphore renderCompleteSemaphore, int imageIndex) {
		boolean shouldResize = false;

		if(size != context.getWindow().getFramebufferSize()) {
			shouldResize = true;
		}

		return shouldResize;
	}

	@Override
	public int acquireNextImage(Semaphore semaphore) {
		boolean shouldResize = false;

		if(size != context.getWindow().getFramebufferSize()) {
			shouldResize = true;
		}

		return shouldResize ? -1 : 0;
	}

	@Override
	public int getImageCount() {
		return 1;
	}

}
