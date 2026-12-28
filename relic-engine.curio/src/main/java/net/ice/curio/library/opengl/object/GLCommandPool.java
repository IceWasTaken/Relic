package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.object.CommandBuffer;

public class GLCommandPool extends CommandPool {

	@Override
	public CommandBuffer createPrimaryCommandBuffer() {
		return new GLCommandBuffer();
	}

	@Override
	public CommandBuffer createSecondaryCommandBuffer() {
		return new GLCommandBuffer();
	}

	@Override
	public CommandBuffer createOneTimePrimaryCommandBuffer() {
		return new GLCommandBuffer();
	}

	@Override
	public CommandBuffer createOneTimeSecondaryCommandBuffer() {
		return new GLCommandBuffer();
	}

	@Override
	public void reset() {

	}

	@Override
	public GLCommandPool setName(String name) {
		return this;
	}
}
