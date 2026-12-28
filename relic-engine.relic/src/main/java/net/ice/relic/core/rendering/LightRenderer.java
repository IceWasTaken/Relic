package net.ice.relic.core.rendering;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.ImageBarrierContext;
import net.ice.curio.graphics.object.pipeline.state.BlendingState;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.graphics.object.pipeline.*;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.heirloom.math.Offset2D;
import net.ice.relic.core.ShadowData;
import net.ice.relic.core.rendering.attachment.LightAttachments;
import net.ice.relic.core.scene.Scene;
import net.ice.relic.core.scene.light.Light;
import org.joml.Vector2i;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public final class LightRenderer extends RenderPass<Renderer> {

	private LightAttachments lightAttachments;
	private RenderingInfo renderingInfo;

	private StorageLayout lightStorageLayout;
	private StorageLayout shadowStorageLayout;
	private StorageLayout lightAttachmentsLayout;
	private StorageLayout sceneInfoLayout;

	private Storage[] lightAttachmentsStorage;
	private Storage[] shadowStorage;
	private Storage[] lightStorage;
	private Storage[] sceneInfoStorage;

	private Buffer[] shadowMatricesBuffers;
	private Buffer[] lightBuffers;

	public LightRenderer(GraphicsContext context) {
		super(context);

	}

	@Override
	public void init(Renderer renderer) {
		this.lightAttachments = new LightAttachments(context);



		StorageLayout.Layout[] imgLayouts = new StorageLayout.Layout[5];
		for (int i = 0; i < 5; i++) {
			imgLayouts[i] = new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER_BOUND, i, 1, Shader.SHADER_STAGE_FRAGMENT);
		}
		this.lightAttachmentsLayout = context.createStorageLayout(imgLayouts);

		this.lightStorageLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.UNIFORM_BUFFER, 0, 1, Shader.SHADER_STAGE_FRAGMENT));
		this.shadowStorageLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.UNIFORM_BUFFER, 0, 1, Shader.SHADER_STAGE_FRAGMENT));
		this.sceneInfoLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.STORAGE_BUFFER, 0, 1, Shader.SHADER_STAGE_FRAGMENT));
		this.lightStorage = context.storageAllocator.create("STORAGE_LIGHTS", 2, lightStorageLayout);
		this.shadowStorage = context.storageAllocator.create("STORAGE_SHADOW_MATRICES", 2, shadowStorageLayout);
		this.sceneInfoStorage = context.storageAllocator.create("LIGHTS_STORAGE_SCENE_INFO", 2, sceneInfoLayout);

		this.lightBuffers = Buffer.BufferAllocator.createBuffer(context)
				.uniformBuffer()
				.preferDeviceMemory()
				.sequentialWrite()
				.hostVisible()
				.debugName("LIGHT_STORAGE")
				.allocate(32 * 1000, 2);

		this.shadowMatricesBuffers = Buffer.BufferAllocator.createBuffer(context)
				.uniformBuffer()
				.preferDeviceMemory()
				.sequentialWrite()
				.hostVisible()
				.debugName("SHADOW_MATRICES_BUFFER")
				.allocate(80 * 3, 2);

		for (int i = 0; i < 2; i++) {
			lightStorage[i].setBuffer(lightBuffers[i], 32 * 1000, lightStorageLayout.getLayouts()[0]);
			shadowStorage[i].setBuffer(shadowMatricesBuffers[i], 80 * 3, shadowStorageLayout.getLayouts()[0]);

			Buffer buff = renderer.bufferManager.getSceneInfoBuffer().getSceneInfoBuffer()[i];
			sceneInfoStorage[i].setBuffer(buff, buff.getSize(), sceneInfoLayout.getLayouts()[0]);
		}

		this.lightAttachmentsStorage = context.storageAllocator.create("STORAGE_LIGHT_ATT", 1, lightAttachmentsLayout);
		List<Texture> attachments = new ArrayList<>();
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(0).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(1).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(2).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(3).getTexture());
		attachments.add(renderer.shadowRenderer.getShadowAttachments().getAttachments().getFirst().getTexture());
		lightAttachmentsStorage[0].setImageAttachments(attachments, context.samplers.SAMPLER_UI, 0);

		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.programName("lights")
						.primitiveType(Pipeline.PrimitiveType.TRIANGLE_STRIP)
						.renderPassAttachments(lightAttachments)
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
								lightAttachmentsLayout,
								sceneInfoLayout,
								lightStorageLayout,
								shadowStorageLayout
						)
		);

		this.renderingInfo = context.createRenderingInfo(
				new RenderingInfo()
						.offset(new Offset2D())
						.extent(context.swapChain.getSize())
						.layerCount(1)
						.colorAttachmentCount(1)
						.attachments(lightAttachments)
		);
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		try(MemoryStack stack = MemoryStack.stackPush()) {

			commandBuffer.colorImageBarrier(
					lightAttachments,
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_TOP_OF_PIPE)
							.destinationStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.sourceAccess(ImageBarrierContext.ACCESS_NONE)
							.destinationAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.isDepth(false)
			);

			commandBuffer.colorImageBarrier(
					renderer.sceneRenderer.getSceneAttachments(),
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_SHADER_READ_ONLY)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_SHADER)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_SHADER_READ)
							.isDepth(false)
			);

			commandBuffer.depthImageBarrier(
					renderer.sceneRenderer.getSceneAttachments(),
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_DEPTH_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_SHADER_READ_ONLY)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_SHADER)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_SHADER_READ)
							.isDepth(true)
			);

			commandBuffer.colorImageBarrier(
					renderer.shadowRenderer.getShadowAttachments(),
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_SHADER_READ_ONLY)
							.sourceStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_SHADER)
							.sourceAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_SHADER_READ)
							.isDepth(false)
			);

			updateShadows(renderer, currentFrame);

			commandBuffer.beginRendering(renderingInfo);
			commandBuffer.bindPipeline(pipeline, true);

			commandBuffer.updateViewport(pipeline, lightAttachments, stack);
			commandBuffer.updateScissor(pipeline, lightAttachments, stack);

			updateLights(renderer.application.getCurrentScene(), currentFrame);

			StorageAllocator alloc = context.storageAllocator;
			LinkedHashSet<String> storage = new LinkedHashSet<>();
			storage.add("STORAGE_LIGHT_ATT");
			storage.add("LIGHTS_STORAGE_SCENE_INFO");
			storage.add("STORAGE_LIGHTS");
			storage.add("STORAGE_SHADOW_MATRICES");

			commandBuffer.bindStorage(pipeline, storage);

			//renderer.sceneRenderer.getPipeline().blitAttachment(pipeline, BufferMask.DEPTH);
//			for (int i = 0; i < 4; i++) {
//				context.attachTexture(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(i).getTexture(), i);
//			}
//			context.attachTexture(renderer.shadowRenderer.getShadowAttachments().getAttachments().getFirst().getTexture(), 4);

			commandBuffer.drawQuad();
			commandBuffer.endRendering();
		}

	}

	public void resize(Renderer renderer, int width, int height) {
		Logger.info("Resizing to: {}", width + "x" + height);

		pipeline.resize(width, height);

		List<Texture> attachments = new ArrayList<>();
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(0).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(1).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(2).getTexture());
		attachments.add(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(3).getTexture());
		attachments.add(renderer.shadowRenderer.getShadowAttachments().getAttachments().getFirst().getTexture());
		lightAttachmentsStorage[0].setImageAttachments(attachments, context.samplers.SAMPLER_UI, 0);

	}

	private void updateShadows(Renderer renderer, int frameIndex) {
		Buffer buffer = shadowMatricesBuffers[frameIndex];

		buffer.map(0);

		for(ShadowData shadowData : renderer.shadowRenderer.getShadows().getShadowData()) {
			buffer.putMatrix4f(shadowData.getProjViewMatrix());
			buffer.putVec4f(new Vector4f(shadowData.getSplitDistance()));
		}

		buffer.unmap();
	}

	private void updateLights(Scene scene, int frameIndex) {
		Buffer buffer = lightBuffers[frameIndex];

		buffer.map(0);

		for (Light light : scene.getLights()) {
			buffer.putVec3f(light.getPosition());
			buffer.putFloat(light.getIntensity());
			buffer.putVec3f(light.getColor().div().vec3f());
			buffer.putInt(light.isDirectional() ? 1 : 0);
		}

		buffer.unmap();
	}

	public LightAttachments getLightAttachments() {
		return lightAttachments;
	}
}
