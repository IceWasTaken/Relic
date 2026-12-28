package net.ice.curio.graphics;

import net.ice.curio.graphics.object.Queue;
import net.ice.heirloom.math.Extent2D;

public abstract class SwapChain {

	public abstract Extent2D getSize();
	public abstract boolean presentImage(Queue presentationQueue, Semaphore renderCompleteSemaphore, int imageIndex);
	public abstract int acquireNextImage(Semaphore semaphore);
	public abstract int getImageCount();
}
