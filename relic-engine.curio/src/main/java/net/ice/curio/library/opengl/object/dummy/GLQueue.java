package net.ice.curio.library.opengl.object.dummy;

import net.ice.curio.graphics.Semaphore;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Queue;

public class GLQueue extends Queue {

	@Override
	public void submit(CommandBuffer commands, Semaphore.SemaphoreSubmitInfo waitSemaphore, Semaphore.SemaphoreSubmitInfo signalSemaphore, Fence fence) {

	}

	@Override
	public void waitIdle() {

	}
}
