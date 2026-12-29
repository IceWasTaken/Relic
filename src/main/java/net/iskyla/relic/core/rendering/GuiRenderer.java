package net.iskyla.relic.core.rendering;

import imgui.ImDrawData;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImVec4;
import imgui.type.ImInt;
import net.iskyla.curio.graphics.*;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.Queue;
import net.iskyla.curio.graphics.object.pipeline.state.BlendingState;
import net.iskyla.curio.graphics.object.pipeline.state.RasterizationState;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.curio.graphics.pass.RenderPass;
import net.iskyla.curio.graphics.object.pipeline.*;
import net.iskyla.curio.graphics.object.resource.Texture;
import net.iskyla.curio.library.stb.Bitmap;
import net.iskyla.heirloom.event.EventManager;
import net.iskyla.heirloom.math.Extent2D;
import net.iskyla.heirloom.math.Offset2D;
import net.iskyla.relic.core.gui.Gui;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.LinkedHashSet;

import static imgui.flag.ImGuiBackendFlags.HasMouseCursors;
import static imgui.flag.ImGuiConfigFlags.*;

public class GuiRenderer extends RenderPass<Renderer> {

	private Vector2f scale;
	private Texture texture;
	private Buffer vertexBuffer;
	private Buffer indexBuffer;
	private RenderPassInput guiInput;
	private RenderingInfo renderingInfo;

	private StorageLayout imageSamplerLayout;
	private Storage[] imageSamplerStorage;

	public GuiRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {
		this.imageSamplerLayout = context.createStorageLayout(
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER_BOUND, 0, 1, Shader.SHADER_STAGE_FRAGMENT)
		);

		this.imageSamplerStorage = context.storageAllocator.create("GUI_INPUT_SAMPLER", 1, imageSamplerLayout);

		this.guiInput = context.createRenderPassInput(
				new RenderPassInput.VertexInput()
						.attributes(3)
						.format(0, RenderPassInput.InputType.VEC2, false)
						.format(1, RenderPassInput.InputType.VEC2, false)
						.format(2, RenderPassInput.InputType.RGBA, true)
		);

		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.drawTo(renderer.postRenderer)
						.programName("gui")
						.rasterizationState(
								new RasterizationState().cullMode(RasterizationState.CullMode.NONE)
						)
						.blendingState(
								new BlendingState()
										.blend(true)
										.blendingEquation(BlendingState.BlendingEquation.ADD)
										.blendingFactor(BlendingState.BlendingFactor.SOURCE_ALPHA, BlendingState.BlendingFactor.ONE_MINUS_SOURCE_ALPHA)
						)
						.storageLayouts(
								imageSamplerLayout
						)
						.renderPassInput(guiInput)
						.pushConstant(Shader.SHADER_STAGE_VERTEX, 8)
		);

		this.renderingInfo = context.createRenderingInfo(
				new RenderingInfo()
						.offset(new Offset2D())
						.extent(context.swapChain.getSize())
						.layerCount(1)
						.attachments(renderer.postRenderer.getPostAttachments())
						.disableClear()
		);

		this.scale = new Vector2f();

		EventManager.addListener(this);

		ImGuiIO imGuiIO = ImGui.getIO();

		imGuiIO.setIniFilename(null);
		imGuiIO.setConfigFlags(NavEnableKeyboard);
		imGuiIO.setBackendFlags(HasMouseCursors);
		imGuiIO.setBackendPlatformName("imgui_java_impl_glfw");
		imGuiIO.setConfigWindowsMoveFromTitleBarOnly(true);
		imGuiIO.addConfigFlags(DockingEnable);
		imGuiIO.addConfigFlags(ViewportsEnable);

		imGuiIO.setDisplaySize(context.getCurio().getWindow().getWindowSize().x, context.getCurio().getWindow().getWindowSize().y);
		imGuiIO.setDisplayFramebufferScale(context.getCurio().getWindow().getFramebufferSize().width(), context.getCurio().getWindow().getFramebufferSize().height());
	}

	public void buildFontAtlas(CommandBuffer buffer, Queue queue) {
		ImGuiIO io = ImGui.getIO();

//        io.getFonts().clear();
//        ImFontConfig config = new ImFontConfig();
//        config.setOversampleH(1);
//        config.setOversampleV(1);
//        config.setPixelSnapH(true);
//        config.setRasterizerMultiply(1.0f);
//
//
//        ImFont font = io.getFonts().addFontFromFileTTF("resources/relic/assets/fonts/ProggyClean.ttf", 10, config);
//        io.getFonts().build();

		ImInt width = new ImInt();
		ImInt height = new ImInt();
		ByteBuffer buf = io.getFonts().getTexDataAsRGBA32(width, height);
		texture = context.createTexture(new Bitmap(width.get(), height.get(), 4, buf));

		buffer.beginRecording();
		texture.init(buffer);
		buffer.endRecording();
		buffer.submit(queue);
		texture.cleanupBuffer();

		imageSamplerStorage[0].setImageAttachment(texture, context.samplers.SAMPLER_UI, 0);
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		Gui guiInstance = renderer.application.getCurrentScene().getGUI();
		if(guiInstance == null) {
			return;
		}
		guiInstance.draw(deltaTime);
		updateBuffers();
		if(vertexBuffer == null || indexBuffer == null) {
			return;
		}

		try(MemoryStack stack = MemoryStack.stackPush()) {
			commandBuffer.beginRendering(renderingInfo);
			commandBuffer.bindPipeline(pipeline, false);

			commandBuffer.updateViewport(pipeline, renderer.postRenderer.getPostAttachments(), stack);
			commandBuffer.updateScissor(pipeline, renderer.postRenderer.getPostAttachments(), stack);

			ImGuiIO io = ImGui.getIO();
			scale.x = 2.0f / io.getDisplaySizeX();
			scale.y = -2.0f / io.getDisplaySizeY();
			guiInput.bind(
					commandBuffer,
					new Buffer[]{vertexBuffer},
					indexBuffer,
					true
			);

//			commandBuffer.bindVertexBuffer(0, new Buffer[]{vertexBuffer});
//			commandBuffer.bindIndexBuffer(indexBuffer, true);

			FloatBuffer pushConstants = stack.mallocFloat(2);
			pushConstants.put(0, 2.0f / io.getDisplaySizeX());
			pushConstants.put(1, -2.0f / io.getDisplaySizeY());
			commandBuffer.pushConstants(pipeline, Shader.SHADER_STAGE_VERTEX, pushConstants);

			ImDrawData drawData = ImGui.getDrawData();

			int commandListsCount = drawData.getCmdListsCount();

			int vertexOffset = 0;
			int indexOffset = 0;

			ImVec4 clipRect = new ImVec4();
			for(int i = 0; i < commandListsCount; i++) {
				int numCmds = drawData.getCmdListCmdBufferSize(i);

				for(int j = 0; j < numCmds; j++) {
					//long textureID = drawData.getCmdListCmdBufferTextureId(i, j);


					drawData.getCmdListCmdBufferClipRect(clipRect, i, j);

//					if(textureID != 0L) {
//						context.attachTexture(Math.toIntExact(textureID), 0);
//					} else {
//						context.attachTexture(texture, 0);
//					}

					LinkedHashSet<String> storage = new LinkedHashSet<>();
					storage.add("GUI_INPUT_SAMPLER");

					commandBuffer.bindStorage(pipeline, storage);

					int elementCount = drawData.getCmdListCmdBufferElemCount(i, j);
					commandBuffer.drawIndexed(
							this,
							elementCount,
							1,
							indexOffset + drawData.getCmdListCmdBufferIdxOffset(i, j),
							vertexOffset + drawData.getCmdListCmdBufferVtxOffset(i, j),
							0
					);
				}
				vertexOffset += drawData.getCmdListVtxBufferSize(i);
				indexOffset += drawData.getCmdListIdxBufferSize(i);
			}

			commandBuffer.endRendering();
		}
	}

	private void updateBuffers() {
		ImDrawData drawData = ImGui.getDrawData();

		if (drawData.ptr == 0) {
			return;
		}

		int vertexBufferSize = drawData.getTotalVtxCount() * 4 * 5;
		int indexBufferSize = drawData.getTotalIdxCount() * 2;

		if (vertexBufferSize == 0 || indexBufferSize == 0) {
			return;
		}

		if(vertexBuffer == null || vertexBuffer.getSize() <= vertexBufferSize) {
			if(vertexBuffer != null) {
				vertexBuffer.cleanup();
			}

			vertexBuffer = Buffer.BufferAllocator.createBuffer(context)
					.vertexBuffer()
					.preferDeviceMemory()
					.sequentialWrite()
					.hostVisible()
					.allocate(vertexBufferSize);

			if(guiInput != null) {
				guiInput.setVertexBuffer(new Buffer[]{vertexBuffer});
			}
		}

		if(indexBuffer == null || indexBuffer.getSize() <= indexBufferSize) {
			if(indexBuffer != null) {
				indexBuffer.cleanup();
			}

			indexBuffer = Buffer.BufferAllocator.createBuffer(context)
					.indexBuffer()
					.preferDeviceMemory()
					.sequentialWrite()
					.hostVisible()
					.allocate(indexBufferSize);

			if(guiInput != null) {
				guiInput.setIndexBuffer(indexBuffer);
			}
		}

		vertexBuffer.map(0);
		indexBuffer.map(0);

		int commandListsCount = drawData.getCmdListsCount();
		for (int i = 0; i < commandListsCount; i++) {
			ByteBuffer imguiVertices = drawData.getCmdListVtxBufferData(i);
			vertexBuffer.put(imguiVertices);

			ByteBuffer imguiIndices = drawData.getCmdListIdxBufferData(i);
			indexBuffer.put(imguiIndices);
		}
		vertexBuffer.flip();
		indexBuffer.flip();

		vertexBuffer.flush();
		indexBuffer.flush();

		vertexBuffer.unmap();
		indexBuffer.unmap();
	}


	public void onWindowResize(Vector2i size) {
		ImGui.getIO().setDisplaySize(size.x, size.y);
	}

	public void onFramebufferResize(Extent2D size) {
		float width = (float) size.width() / context.getCurio().getWindow().getWindowSize().x;
		float height = (float) size.height() / context.getCurio().getWindow().getWindowSize().y;
		ImGui.getIO().setDisplayFramebufferScale(width, height);
	}
}
