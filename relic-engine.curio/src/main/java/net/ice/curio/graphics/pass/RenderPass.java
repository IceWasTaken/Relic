package net.ice.curio.graphics.pass;

import net.ice.curio.graphics.AbstractRenderer;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import org.tinylog.Logger;

import java.util.concurrent.TimeUnit;

public abstract class RenderPass<T extends AbstractRenderer> {

	protected final GraphicsContext context;
	protected Pipeline pipeline;

	protected long initializeStartTime;

	public RenderPass(GraphicsContext context) {
		this.context = context;
	}

	public void initialize(T renderer) {
		beginInitialize();
		init(renderer);
		endInitialize();
	}

	protected abstract void init(T renderer);
	public abstract void render(T renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime);

	public Pipeline getPipeline() {
		return pipeline;
	}

	protected void beginInitialize() {
		Logger.debug("Initializing {}", this.getClass().getSimpleName());
		initializeStartTime = System.nanoTime();
	}

	protected void endInitialize() {
		long time = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - initializeStartTime);
		if(time <= 0) {
			Logger.debug("Initialized in <{}ms\n",  time);
		} else {
			Logger.debug("Initialized in {}ms\n",  time);
		}
	}
}
