package net.ice.curio.graphics.object.pipeline;

import net.ice.curio.graphics.GraphicsContext;

public abstract class ComputePipeline {

	protected final GraphicsContext context;

	public ComputePipeline(GraphicsContext context) {
		this.context = context;
	}

	public abstract void bindPipeline();
}
