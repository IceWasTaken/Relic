package net.ice.relic.core.rendering;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.ImageBarrierContext;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.graphics.object.pipeline.state.BlendingState;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.heirloom.math.Offset2D;
import net.ice.relic.core.rendering.attachment.PostAttachments;
import org.joml.Vector2i;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

import java.util.LinkedHashSet;
import java.util.List;

public final class PostRenderer extends RenderPass<Renderer> {

	private PostAttachments postAttachments;
	private StorageLayout inputSamplerLayout;
	private Storage[] inputSamplerStorage;
	private RenderingInfo renderingInfo;


	public PostRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {
		this.postAttachments = new PostAttachments(context);

		this.inputSamplerLayout = context.createStorageLayout(
				new StorageLayout.Layout(
						StorageLayout.Type.COMBINED_SAMPLER_BOUND,
						0,
						1,
						Shader.SHADER_STAGE_FRAGMENT
				)
		);

		this.inputSamplerStorage = context.storageAllocator.create("STORAGE_POST_ATT", 1, inputSamplerLayout);
		this.inputSamplerStorage[0].setImageAttachment(
				renderer.lightRenderer.getLightAttachments().getAttachments().get(0).getTexture().getHandle(),
				context.samplers.SAMPLER_UI,
				0
		);
		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.programName("post")
						.primitiveType(Pipeline.PrimitiveType.TRIANGLE_STRIP)
						.renderPassAttachments(postAttachments)
						.rasterizationState(
								new RasterizationState()
										.cullMode(RasterizationState.CullMode.NONE)
						)
						.blendingState(
								new BlendingState()
										.blend(true)
										.blendingEquation(BlendingState.BlendingEquation.ADD)
										.sourceColorBlendingFactor(BlendingState.BlendingFactor.SOURCE_ALPHA)
										.destinationColorBlendingFactor(BlendingState.BlendingFactor.ONE_MINUS_SOURCE_ALPHA)
										.sourceAlphaBlendingFactor(BlendingState.BlendingFactor.SOURCE_ALPHA)
										.destinationAlphaBlendingFactor(BlendingState.BlendingFactor.ZERO)
						)
						.storageLayouts(
								inputSamplerLayout
						)
		);

		this.renderingInfo = context.createRenderingInfo(
				new RenderingInfo()
						.offset(new Offset2D())
						.extent(context.swapChain.getSize())
						.layerCount(1)
						.colorAttachmentCount(1)
						.attachments(postAttachments)
		);
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			commandBuffer.colorImageBarrier(
					renderer.lightRenderer.getLightAttachments(),
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_SHADER_READ_ONLY)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_SHADER)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_SHADER_READ)
							.isDepth(false)
			);

			commandBuffer.colorImageBarrier(
					postAttachments,
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_TOP_OF_PIPE)
							.destinationStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.sourceAccess(ImageBarrierContext.ACCESS_NONE)
							.destinationAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.isDepth(false)
			);

			commandBuffer.beginRendering(renderingInfo);
			commandBuffer.bindPipeline(pipeline, true);

			commandBuffer.updateViewport(pipeline, postAttachments, stack);
			commandBuffer.updateScissor(pipeline, postAttachments, stack);

			LinkedHashSet<String> storage = new LinkedHashSet<>();
			storage.add("STORAGE_POST_ATT");

			commandBuffer.bindStorage(pipeline, storage);
			commandBuffer.drawQuad();
			commandBuffer.endRendering();
		}

	}

	public void resize(Renderer renderer, int width, int height) {
		Logger.info("Resizing to: {}", width + "x" + height);
		pipeline.resize(width, height);

		inputSamplerStorage[0].setImageAttachment(
				renderer.lightRenderer.getLightAttachments().getAttachments().get(0).getTexture(),
				context.samplers.SAMPLER_UI,
				0
		);
	}

	public PostAttachments getPostAttachments() {
		return postAttachments;
	}
}
