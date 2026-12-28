package net.ice.curio.graphics;

import net.ice.curio.graphics.object.CommandBuffer;

public abstract class CommandPool implements NameableObject<CommandPool> {

	public abstract CommandBuffer createPrimaryCommandBuffer();
	public abstract CommandBuffer createSecondaryCommandBuffer();
	public abstract CommandBuffer createOneTimePrimaryCommandBuffer();
	public abstract CommandBuffer createOneTimeSecondaryCommandBuffer();

	public abstract void reset();

	public long getHandle() {
		return 0;
	}
}
