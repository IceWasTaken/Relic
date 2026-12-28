package net.ice.curio.graphics;

public abstract class Semaphore {

	public abstract SemaphoreSubmitInfo generateSubmitInfo(boolean bottomOfPipe);

	public interface SemaphoreSubmitInfo {

		long stageMask();
		long semaphore();

	}
}
