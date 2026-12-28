package net.ice.relic.core.rendering;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.ImageBarrierContext;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.graphics.object.pipeline.*;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.library.opengl.OpenGLContext;
import net.ice.heirloom.math.Extent2D;
import net.ice.heirloom.math.Offset2D;
import net.ice.relic.core.ShadowData;
import net.ice.relic.core.Shadows;
import net.ice.relic.core.rendering.attachment.ShadowAttachments;
import org.joml.Vector2i;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.LinkedHashSet;

public final class ShadowRenderer extends RenderPass<Renderer> {

	private ShadowAttachments shadowAttachments;
	private RenderingInfo renderingInfo;
	private ByteBuffer pushConstantsBuffer;

	private StorageLayout geomProjLayout;
	private StorageLayout materialsLayout;
	private StorageLayout textureMapsLayout;

	private Storage[] shadowMaterialsStorage;
	private Storage[] shadowProjStorage;

	private Buffer[] geomProjBuffers;

	private final Shadows shadows;

	public ShadowRenderer(GraphicsContext context) {
		super(context);

		this.shadows = new Shadows();
	}

	@Override
	public void init(Renderer renderer) {
		this.shadowAttachments = new ShadowAttachments(context);
		this.pushConstantsBuffer = MemoryUtil.memAlloc(8);


		this.geomProjLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.UNIFORM_BUFFER, 0, 1, Shader.SHADER_STAGE_GEOMETRY));
		this.materialsLayout = context.createStorageLayout(new StorageLayout.Layout(StorageLayout.Type.STORAGE_BUFFER, 0, 1, Shader.SHADER_STAGE_FRAGMENT));

		this.shadowMaterialsStorage = context.storageAllocator.create("SHADOW_STORAGE_MATERIALS", 2, materialsLayout);
		for (int i = 0; i < 2; i++) {
			Buffer materialBuffer = renderer.bufferManager.getInstanceBuffer().getMaterialBuffer(i);
			shadowMaterialsStorage[i].setBuffer(materialBuffer, materialBuffer.getSize(), materialsLayout.getLayouts()[0]);
		}

		this.shadowProjStorage = context.storageAllocator.create("SHADOW_STORAGE_SHADOW_PROJ", 2, geomProjLayout);
		this.geomProjBuffers = new Buffer[2];
		for (int i = 0; i < 2; i++) {
			geomProjBuffers[i] = Buffer.BufferAllocator.createBuffer(context)
					.uniformBuffer()
					.preferDeviceMemory()
					.sequentialWrite()
					.hostVisible()
					.debugName("SHADOW_MATRICES_BUFFER")
					.allocate(64 * 3);

			shadowProjStorage[i].setBuffer(geomProjBuffers[i], 64 * 3, geomProjLayout.getLayouts()[0]);
		}

		this.textureMapsLayout = context.createStorageLayout(
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER, 0, 1024, Shader.SHADER_STAGE_FRAGMENT),
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER, 1, 1024, Shader.SHADER_STAGE_FRAGMENT),
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER, 2, 1024, Shader.SHADER_STAGE_FRAGMENT)
		);

		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.programName("shadow")
						.renderPassAttachments(shadowAttachments)
						.rasterizationState(
								new RasterizationState()
										.polygonMode(RasterizationState.PolygonMode.FILL)
										.frontFace(RasterizationState.FrontFace.COUNTER_CLOCKWISE)
										.cullMode(RasterizationState.CullMode.BACK)
					 					.clampDepth(true)
										.lineWidth(1.0f)
						)
						.depthState(
								new DepthState()
										.depthTest(true)
										.depthWrite(true)
										.compareFunction(DepthState.CompareFunction.LESS)
										.depthBoundTest(false)
										.stencilTest(false)
						)
						.storageLayouts(
								geomProjLayout,
								materialsLayout,
								textureMapsLayout
						)
						.pushConstant(Shader.SHADER_STAGE_VERTEX, 8)
						.reverseZ(false)
						.renderPassInput(renderer.vertexInputStructure)
		);

		this.renderingInfo = context.createRenderingInfo(
				new RenderingInfo()
						.offset(new Offset2D())
						.extent(new Extent2D(4096))
						.layerCount(3)
						.attachments(shadowAttachments)
		);
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			shadows.update(renderer.application.getCurrentScene());

			commandBuffer.colorImageBarrier(
					shadowAttachments,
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
					shadowAttachments,
					new ImageBarrierContext()
							.oldLayout(ImageBarrierContext.IMAGE_LAYOUT_UNDEFINED)
							.newLayout(ImageBarrierContext.IMAGE_LAYOUT_DEPTH_ATTACHMENT)
							.sourceStage(ImageBarrierContext.STAGE_EARLY_FRAGMENT_TESTS)
							.destinationStage(ImageBarrierContext.STAGE_EARLY_FRAGMENT_TESTS)
							.sourceAccess(ImageBarrierContext.ACCESS_DEPTH_ATTACHMENT_WRITE)
							.destinationAccess(ImageBarrierContext.ACCESS_DEPTH_ATTACHMENT_RW)
							.isDepth(true)
			);

			commandBuffer.beginRendering(renderingInfo);
			commandBuffer.bindPipeline(pipeline, true);

			geomProjBuffers[currentFrame].map(0);
			int i = 0;
			for(ShadowData shadowData : shadows.getShadowData()) {
				geomProjBuffers[currentFrame].putMatrix4f(i * 64, shadowData.getProjViewMatrix());
				i++;
			}
			geomProjBuffers[currentFrame].unmap();

			commandBuffer.updateViewport(pipeline, shadowAttachments, stack);
			commandBuffer.updateScissor(pipeline, shadowAttachments, stack);

			LinkedHashSet<String> storage = new LinkedHashSet<>();
			storage.add("SHADOW_STORAGE_SHADOW_PROJ");
			storage.add("SHADOW_STORAGE_MATERIALS");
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
	}

	public ShadowAttachments getShadowAttachments() {
		return shadowAttachments;
	}

	public Shadows getShadows() {
		return shadows;
	}
}
