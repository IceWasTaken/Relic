package net.ice.curio.graphics.object;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.pass.ComputePass;
import net.ice.curio.graphics.pass.RenderPass;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.LinkedHashSet;

//i should probably just make this an interface, huh
public abstract class CommandBuffer implements NameableObject<CommandBuffer> {

	public void cleanup(CommandPool pool) {}

	public void submit(Queue queue) {}
	public void reset() {}

	public void beginRecording() {}
	public void endRecording() {}

	public void bindStorage(Pipeline pipeline, LinkedHashSet<String> storage) {}
	public void bindVertexBuffer(int firstBinding, Buffer[] buffers) {}
	public void bindIndexBuffer(Buffer buffer, boolean useShort) {}

	public void pushConstants(Pipeline pipeline, int stage, Buffer storage) {}
	public void pushConstants(Pipeline pipeline, int stage, ByteBuffer storage) {}
	public void pushConstants(Pipeline pipeline, int stage, FloatBuffer storage) {}

	public void drawQuad() {}

	//i forgot why i depricated this but whatever
	//oh yeah it's because all the usages got replace with drawQuad
	@Deprecated
	public void draw(RenderPass<?> pass, int count, int instanceCount, int firstVertex, int firstInstance) {}
	public void drawIndexed(RenderPass<?> pass, int count, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {}

	public void drawIndirect(RenderPass<?> pass, Buffer buffer, int count) {}

	public void colorImageBarrier(RenderPassAttachments attachments, ImageBarrierContext context) {}
	public void colorImageBarrier(Attachment attachment, ImageBarrierContext context) {}
	public void depthImageBarrier(RenderPassAttachments attachments, ImageBarrierContext context) {}

	public void pipelineBarrier(Object dependencyInfo) {}
	public void transferBuffer(Buffer.TransferBuffer transferBuffer, int sourceOffset, int destinationOffset) {}
	public void transferBuffer(Buffer.TransferBuffer transferBuffer) {
		this.transferBuffer(transferBuffer, 0, 0);
	}
	public void postTransferBufferIndirectBarrier(Buffer buffer) {}


	public void compute(ComputePass<?> pass) {}
	public void bindPipeline(Pipeline pipeline, boolean clear) {}
	public void bindPipeline(Pipeline pipeline) {
		bindPipeline(pipeline, false);
	}

	public void beginRendering(RenderingInfo info) {}
	public void endRendering() {}

	public void updateViewport(Pipeline pipeline, RenderPassAttachments attachments, MemoryStack stack) {}
	public void updateScissor(Pipeline pipeline, RenderPassAttachments attachments, MemoryStack stack) {}

	public void submitToCommandBuffer(CommandBuffer primary) {}
}
