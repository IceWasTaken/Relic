package net.ice.relic.core.rendering;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.ImageBarrierContext;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.heirloom.math.Offset2D;
import net.ice.relic.core.rendering.attachment.SwapAttachments;
import org.joml.Vector2i;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

import java.util.LinkedHashSet;
import java.util.List;

public final class SwapRenderer extends RenderPass<Renderer> {

	private RenderingInfo[] renderingInfo;
	private SwapAttachments swapAttachments;

	private Storage[] swapAttachmentsStorage;

	public SwapRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {
		StorageLayout attLayout = context.createStorageLayout(
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER_BOUND, 0, 1, Shader.SHADER_STAGE_FRAGMENT)
		);

		List<Texture> attachments = List.of(
			renderer.postRenderer.getPostAttachments().getAttachments().get(0).getTexture()
		);

		StorageAllocator alloc = context.storageAllocator;
		this.swapAttachmentsStorage = alloc.create("SWAP_STORAGE_TEXTURE", 1, attLayout);
		swapAttachmentsStorage[0].setImageAttachments(attachments, context.samplers.SAMPLER_UI, 0);

		this.swapAttachments = new SwapAttachments(context);

		this.pipeline = context.createSwapChainPipeline(
				new Pipeline.PipelineBuilder(context)
						.primitiveType(Pipeline.PrimitiveType.TRIANGLE_STRIP)
						.programName("swap")
						.storageLayouts(
								attLayout
						)
		);

		SwapChain swapChain = context.swapChain;

		this.renderingInfo = new RenderingInfo[swapChain.getImageCount()];
		int i = 0;
		for(Attachment attachment : swapAttachments.getSwapChainAttachments()) {
			this.renderingInfo[i] = context.createRenderingInfo(new RenderingInfo()
							.offset(new Offset2D())
							.extent(context.swapChain.getSize())
							.layerCount(1)
							.colorAttachmentCount(1)
							.attachment(attachment)
					);
			i++;
		}
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		try (MemoryStack stack = MemoryStack.stackPush()) {

			commandBuffer.colorImageBarrier(
					swapAttachments.getSwapChainAttachments()[currentFrame],
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.sourceAccess(ImageBarrierContext.ACCESS_NONE)
							.destinationAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.isDepth(false)
			);

			commandBuffer.colorImageBarrier(renderer.postRenderer.getPostAttachments(),
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_SHADER_READ_ONLY)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_SHADER)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_SHADER_READ)
							.isDepth(false)
			);

			commandBuffer.beginRendering(renderingInfo[currentFrame]);
			commandBuffer.bindPipeline(pipeline, true);
			commandBuffer.updateViewport(pipeline, swapAttachments, stack);
			commandBuffer.updateScissor(pipeline, swapAttachments, stack);

			StorageAllocator alloc = context.storageAllocator;
			LinkedHashSet<String> storage = new LinkedHashSet<>();
			storage.add("SWAP_STORAGE_TEXTURE");
			commandBuffer.bindStorage(pipeline, storage);
			commandBuffer.drawQuad();

			commandBuffer.endRendering();

			commandBuffer.colorImageBarrier(
					swapAttachments.getSwapChainAttachments()[currentFrame],
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_PRESENT)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_BOTTOM_OF_PIPE)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_READ | ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationStage(ImageBarrierContext.ACCESS_NONE)
							.isDepth(false)
					);
		}

	}

	public void resize(Renderer renderer, int width, int height) {
		Logger.info("Resizing to: {}", width + "x" + height);
		pipeline.resize(width, height);

		List<Texture> attachments = List.of(
				renderer.postRenderer.getPostAttachments().getAttachments().get(0).getTexture()
		);

		swapAttachmentsStorage[0].setImageAttachments(attachments, context.samplers.SAMPLER_UI, 0);
	}
}
