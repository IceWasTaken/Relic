package net.ice.curio.graphics.pass;

import net.ice.curio.graphics.AbstractRenderer;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.pipeline.ComputePipeline;

public abstract class ComputePass<T extends AbstractRenderer> {

	protected ComputePipeline pipeline;
	protected final GraphicsContext context;

	public ComputePass(GraphicsContext context) {
		this.context = context;
	}

	public abstract void init(T renderer, CommandBuffer commandBuffer);
	public abstract void compute(T renderer, CommandBuffer commandBuffer);
}
