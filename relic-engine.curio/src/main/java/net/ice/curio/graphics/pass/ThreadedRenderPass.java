package net.ice.curio.graphics.pass;

import net.ice.curio.graphics.AbstractRenderer;
import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;

public abstract class ThreadedRenderPass<T extends AbstractRenderer> extends RenderPass<T> {

	protected CommandPool[] commandPools;
	protected CommandBuffer[] commandBuffers;

	public ThreadedRenderPass(GraphicsContext context) {
		super(context);

		this.commandPools = new CommandPool[2];
		this.commandBuffers = new CommandBuffer[2];
	}

	@Override
	public void initialize(T renderer) {
		beginInitialize();
		for (int i = 0; i < 2; i++) {
			commandPools[i] = context.createCommandPool(0, false);
			commandBuffers[i] = commandPools[i].createOneTimeSecondaryCommandBuffer();
		}

		init(renderer);
		endInitialize();
	}

	public abstract void init(T renderer);
	public abstract CommandBuffer render(T renderer, int currentFrame);

	@Override
	public void render(T renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {

	}

	public void reset(int currentFrame) {
		commandBuffers[currentFrame].reset();
	}
}
