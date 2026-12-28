package net.ice.curio.graphics.object;

import net.ice.curio.graphics.Semaphore;
import net.ice.curio.graphics.memory.Fence;

public abstract class Queue {

	public abstract void submit(CommandBuffer commands, Semaphore.SemaphoreSubmitInfo waitSemaphore, Semaphore.SemaphoreSubmitInfo signalSemaphore, Fence fence);
	public abstract void waitIdle();
}
