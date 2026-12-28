package net.ice.curio.library.opengl.object.dummy;

import net.ice.curio.graphics.Semaphore;

public class GLSemaphore extends Semaphore {

	@Override
	public SemaphoreSubmitInfo generateSubmitInfo(boolean bottomOfPipe) {
		return new SemaphoreSubmitInfo() {
			@Override
			public long stageMask() {
				return 0;
			}

			@Override
			public long semaphore() {
				return 0;
			}
		};
	}
}
