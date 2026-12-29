package net.iskyla.relic.core.rendering;

import net.iskyla.curio.graphics.*;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.ImageBarrierContext;
import net.iskyla.curio.graphics.object.pipeline.Shader;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.curio.graphics.object.pipeline.*;
import net.iskyla.curio.graphics.pass.ThreadedRenderPass;
import net.iskyla.curio.library.opengl.OpenGLContext;
import net.iskyla.heirloom.math.Offset2D;
import net.iskyla.relic.core.rendering.attachment.SceneAttachments;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.util.LinkedHashSet;

public final class SceneRenderer extends ThreadedRenderPass<Renderer> {

	private SceneAttachments sceneAttachments;
	private RenderingInfo renderingInfo;
	private ByteBuffer pushConstantsBuffer;

	private StorageLayout instanceBuffer;
	private StorageLayout sceneInfoLayout;
	private StorageLayout materialsLayout;
	private StorageLayout textureMapsLayout;

	public SceneRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {
		this.sceneAttachments = new SceneAttachments(context);
		this.pushConstantsBuffer = MemoryUtil.memAlloc(8);

		this.sceneInfoLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.STORAGE_BUFFER, 0, 1, Shader.SHADER_STAGE_VERTEX));
		Storage[] storage = context.storageAllocator.create("SCENE_STORAGE_SCENE_INFO", 2, sceneInfoLayout);
		for (int i = 0; i < 2; i++) {
			Buffer buff = renderer.bufferManager.getSceneInfoBuffer().getSceneInfoBuffer()[i];
			storage[i].setBuffer(buff, buff.getSize(), sceneInfoLayout.getLayouts()[0]);
		}

		this.materialsLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.STORAGE_BUFFER, 0, 1, Shader.SHADER_STAGE_FRAGMENT));
		storage = context.storageAllocator.create("SCENE_STORAGE_MATERIALS", 2, materialsLayout);
		for (int i = 0; i < 2; i++) {
			Buffer materialBuffer = renderer.bufferManager.getInstanceBuffer().getMaterialBuffer(i);
			storage[i].setBuffer(materialBuffer, materialBuffer.getSize(), materialsLayout.getLayouts()[0]);
		}

		this.textureMapsLayout = context.createStorageLayout(
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER, 0, 1024, Shader.SHADER_STAGE_FRAGMENT)
		);



		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.programName("scene")
						.renderPassAttachments(sceneAttachments)
						.storageLayouts(
								sceneInfoLayout,
								materialsLayout,
								textureMapsLayout
						)
						.pushConstant(Shader.SHADER_STAGE_VERTEX, 8)
						.renderPassInput(renderer.vertexInputStructure)
		);

		this.renderingInfo = context.createRenderingInfo(
				new RenderingInfo()
						.offset(new Offset2D())
						.extent(context.swapChain.getSize())
						.layerCount(1)
						.attachments(sceneAttachments)
		);
	}

	@Override
	public CommandBuffer render(Renderer renderer, int currentFrame) {
		CommandBuffer commandBuffer = commandBuffers[currentFrame];

		commandPools[currentFrame].reset();
		commandBuffer.beginRecording();

		try(MemoryStack stack = MemoryStack.stackPush()) {
			commandBuffer.colorImageBarrier(
					sceneAttachments,
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_COLOR_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_TOP_OF_PIPE)
							.destinationStage(ImageBarrierContext.STAGE_COLOR_ATTACHMENT_OUTPUT)
							.sourceAccess(ImageBarrierContext.ACCESS_NONE)
							.destinationAccess(ImageBarrierContext.ACCESS_COLOR_ATTACHMENT_WRITE)
							.isDepth(false)
			);

			commandBuffer.depthImageBarrier(
					sceneAttachments,
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_DEPTH_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_FRAGMENT_TESTS)
							.destinationStage(ImageBarrierContext.STAGE_FRAGMENT_TESTS)
							.sourceAccess(ImageBarrierContext.ACCESS_DEPTH_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_DEPTH_ATTACHMENT_RW)
							.isDepth(true)
			);

			commandBuffer.bindVertexBuffer(0, new Buffer[]{renderer.bufferManager.getMeshBuffer().getStaticVertexBuffer(currentFrame)});
			commandBuffer.bindIndexBuffer(renderer.bufferManager.getMeshBuffer().getStaticIndexBuffer(currentFrame), false);

			commandBuffer.beginRendering(renderingInfo);
			commandBuffer.bindPipeline(pipeline, true);

			commandBuffer.updateViewport(pipeline, sceneAttachments, stack);
			commandBuffer.updateScissor(pipeline, sceneAttachments, stack);

			LinkedHashSet<String> storage = new LinkedHashSet<>();
			storage.add("SCENE_STORAGE_SCENE_INFO");
			storage.add("SCENE_STORAGE_MATERIALS");
			storage.add("TEXTURE_STORAGE");

			commandBuffer.bindStorage(pipeline, storage);

			if(context instanceof OpenGLContext) {
				commandBuffer.pushConstants(pipeline, Shader.SHADER_STAGE_VERTEX, renderer.bufferManager.getInstanceBuffer().getInstanceBuffer(currentFrame));
			} else {
				pushConstantsBuffer.putLong(0, renderer.bufferManager.getInstanceBuffer().getInstanceBuffer(currentFrame).getAddress());
				commandBuffer.pushConstants(pipeline, Shader.SHADER_STAGE_VERTEX, pushConstantsBuffer);
			}

			commandBuffer.drawIndirect(this, renderer.bufferManager.getStaticCommandBuffer().getBuffer(currentFrame), renderer.bufferManager.getStaticCommandBuffer().getDrawCount());
			commandBuffer.endRendering();
		}

		commandBuffer.endRecording();

		return commandBuffer;
	}

	public void resize(int width, int height) {
		Logger.info("Resizing to: {}", width + "x" + height);
		pipeline.resize(width, height);
	}

	public SceneAttachments getSceneAttachments() {
		return sceneAttachments;
	}
}
