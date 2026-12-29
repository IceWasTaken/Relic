package net.iskyla.relic.core.rendering;

import net.iskyla.curio.Curio;
import net.iskyla.curio.graphics.AbstractRenderer;
import net.iskyla.curio.graphics.CommandPool;
import net.iskyla.curio.graphics.RenderPassInput;
import net.iskyla.curio.graphics.Semaphore;
import net.iskyla.curio.graphics.memory.Fence;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.Queue;
import net.iskyla.heirloom.math.Extent2D;
import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.core.rendering.buffers.BufferManager;
import net.iskyla.relic.core.scene.Scene;
import org.joml.Vector2i;
import org.tinylog.Logger;

import java.util.concurrent.*;

public final class Renderer extends AbstractRenderer {

	public static final int FRAME_COUNT = 2;

	private CommandPool[] commandPools = new CommandPool[FRAME_COUNT];
	private CommandBuffer[] commandBuffers = new CommandBuffer[FRAME_COUNT];
	private Fence[] fences = new Fence[FRAME_COUNT];
	private Semaphore[] presentationCompleteSemaphores = new Semaphore[FRAME_COUNT];
	private Semaphore[] renderCompleteSemaphores = new Semaphore[3];
	private Queue graphicsQueue;
	private Queue presentationQueue;

	private int currentFrame = 0;
	private boolean resize;

	final BufferManager bufferManager;

	final SceneRenderer sceneRenderer;
	final ShadowRenderer shadowRenderer;
	final LightRenderer lightRenderer;
	final ParticleCompute particleCompute;
	final ParticleRenderer particleRenderer;
	final PostRenderer postRenderer;
	final SwapRenderer swapRenderer;

	final DebugRenderer debugRenderer;
	final GuiRenderer guiRenderer;

	final RelicApplication application;

	RenderPassInput vertexInputStructure;


	public Renderer(Curio curio, RelicApplication application) {
		super(curio);
		this.application = application;

		this.bufferManager = new BufferManager(curio.getGraphicsContext(), application);

		this.sceneRenderer = new SceneRenderer(context);
		this.shadowRenderer = new ShadowRenderer(context);
		this.lightRenderer = new LightRenderer(context);
		this.particleCompute = new ParticleCompute(context);
		this.particleRenderer = new ParticleRenderer(context);
		this.postRenderer = new PostRenderer(context);
		this.swapRenderer = new SwapRenderer(context);

		this.debugRenderer = new DebugRenderer(context);
		this.guiRenderer = new GuiRenderer(context);
	}

	@Override
	public void init() {
		long start = System.nanoTime();
		for(int i = 0; i < FRAME_COUNT; i++) {
			this.commandPools[i] = context.createCommandPool(0, false).setName("CP" + i);
			this.commandBuffers[i] = commandPools[i].createOneTimePrimaryCommandBuffer().setName("CB" + i);
			this.fences[i] = context.createFence(true);
			this.presentationCompleteSemaphores[i] = context.createSemaphore();
		}
		for (int i = 0; i < 3; i++) {
			this.renderCompleteSemaphores[i] = context.createSemaphore();
		}

		this.graphicsQueue = context.createGraphicsQueue();
		this.presentationQueue = context.createPresentationQueue();

		application.getTextureCache().init(context, commandPools[0], graphicsQueue);

		bufferManager.init();

		this.vertexInputStructure = context.createRenderPassInput(
				new RenderPassInput.VertexInput()
						.attributes(5)
						.format(0, RenderPassInput.InputType.VEC3, false) //pos
						.format(1, RenderPassInput.InputType.VEC3, false) //normal
						.format(2, RenderPassInput.InputType.VEC3, false) //tangent
						.format(3, RenderPassInput.InputType.VEC3, false) // bitangent
						.format(4, RenderPassInput.InputType.VEC2, false) //texture coord
		);

		Logger.debug("Initializing renderers\n");

		sceneRenderer.initialize(this);
		shadowRenderer.initialize(this);
		lightRenderer.initialize(this);
		//particleCompute.initialize(this, commandBuffer);
		//particleRenderer.initialize(this, commandBuffer);
		postRenderer.initialize(this);
		//debugRenderer.initialize(this, commandBuffer);
		guiRenderer.initialize(this);
		swapRenderer.initialize(this);

		long time = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
		if(time <= 0) {
			Logger.debug("[Renderer]: Initialized renderer in <{}ms", time);
		} else {
			Logger.debug("[Renderer]: Initialized renderer in {}ms", time);
		}

		CommandBuffer cb = commandPools[0].createOneTimePrimaryCommandBuffer();
		guiRenderer.buildFontAtlas(cb, graphicsQueue);
	}

	@Override
	public void render(float deltaTime) {
		fences[currentFrame].waitSync();

		CommandBuffer commandBuffer = commandBuffers[currentFrame];
		commandPools[currentFrame].reset();
		commandBuffer.beginRecording();

		bufferManager.update(commandPools[currentFrame], graphicsQueue, currentFrame);
		context.useBuffers(
				commandBuffer,
				bufferManager.getMeshBuffer().getStaticVertexBuffer(currentFrame),
				bufferManager.getMeshBuffer().getStaticIndexBuffer(currentFrame),
				currentFrame,
				false
		);

//		commandBuffer.bindVertexBuffer(0, new Buffer[]{bufferManager.getMeshBuffer().getStaticVertexBuffer(currentFrame)});
//		commandBuffer.bindIndexBuffer(bufferManager.getMeshBuffer().getStaticIndexBuffer(currentFrame), false);

		CommandBuffer sceneCommands = null;
		CommandBuffer shadowCommands = null;
		if(context.supportsMultithreading()) {
			try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
				Future<CommandBuffer> sceneCommandBuffer = executor.submit(() -> sceneRenderer.render(this, currentFrame));
				//Future<CommandBuffer> shadowCommandBuffer = executor.submit(() -> shadowRenderer.render(this, currentFrame));

				sceneCommands = sceneCommandBuffer.get();
			} catch (ExecutionException | InterruptedException e) {
				throw new RuntimeException(e);
			}
		} else {
			sceneCommands = sceneRenderer.render(this, currentFrame);
		}

		sceneCommands.submitToCommandBuffer(commandBuffer);

		shadowRenderer.render(this, commandBuffer, currentFrame, deltaTime);

		lightRenderer.render(this, commandBuffer, currentFrame, deltaTime);

//		particleCompute.compute(this, commandBuffer);
//		particleRenderer.render(this, commandBuffer);

		postRenderer.render(this, commandBuffer, currentFrame, deltaTime);
//		debugRenderer.render(this, commandBuffer);
		guiRenderer.render(this, commandBuffer, currentFrame, deltaTime);

		int imageIndex = context.swapChain.acquireNextImage(presentationCompleteSemaphores[currentFrame]);
		if(resize || imageIndex < 0) {
			resizeFramebuffer(context.getWindow().getFramebufferSize());
			return;
		}

		swapRenderer.render(this, commandBuffer, imageIndex, deltaTime);

		commandBuffer.endRecording();

		fences[currentFrame].sync();
		Semaphore.SemaphoreSubmitInfo presSubmitInfo = presentationCompleteSemaphores[currentFrame].generateSubmitInfo(false);
		Semaphore.SemaphoreSubmitInfo renderCompleteInfo = renderCompleteSemaphores[imageIndex].generateSubmitInfo(true);

		graphicsQueue.submit(commandBuffer, presSubmitInfo, renderCompleteInfo, fences[currentFrame]);

		resize = context.swapChain.presentImage(presentationQueue, renderCompleteSemaphores[imageIndex], imageIndex);

		currentFrame = (currentFrame + 1) % FRAME_COUNT;

	}

	@Override
	public void destroy() {

	}

	@Override
	public void resizeWindow(Vector2i size) {
		this.guiRenderer.onWindowResize(size);
	}

	@Override
	public void resizeFramebuffer(Extent2D size) {
		int width = size.width();
		int height = size.height();

		this.guiRenderer.onFramebufferResize(size);

		this.sceneRenderer.resize(width, height);
		this.lightRenderer.resize(this, width, height);
		this.postRenderer.resize(this, width, height);
		this.swapRenderer.resize(this, width, height);
		//this.debugRenderer.getPipeline().resize(width, height);
		//this.guiRenderer.getPipeline().resize(width, height);

		this.application.getCurrentScene().getMatrix().updateProjMatrix(width, height);

	}

	public Scene getCurrentScene() {
		return application.getCurrentScene();
	}

	public BufferManager getBufferManager() {
		return bufferManager;
	}


}
