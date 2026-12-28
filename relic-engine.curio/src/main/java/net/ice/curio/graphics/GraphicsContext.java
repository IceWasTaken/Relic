package net.ice.curio.graphics;

import net.ice.curio.Curio;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.*;
import net.ice.curio.graphics.object.pipeline.*;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.opengl.OpenGLContext;
import net.ice.curio.library.shaderc.ShaderCompiler;
import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.window.Window;
import net.ice.heirloom.color.RGBColor;
import net.ice.heirloom.io.resource.Resource;

public abstract class GraphicsContext {

    protected static GraphicsContext INSTANCE;

    protected Curio curio;

    public Samplers samplers;
    public SwapChain swapChain;
    public Backend backendType;
    public ShaderCompiler shaderCompiler;
    public StorageAllocator storageAllocator;

    public abstract void setupWindowAttributes(Window window);

    protected GraphicsContext(Curio curio, Backend backendType) {
        this.curio = curio;
        this.backendType = backendType;
        this.shaderCompiler = new ShaderCompiler(curio);
    }

    public void init() {
        initContext();

        this.samplers = createSamplers();
        this.storageAllocator = createStorageAllocator();
        this.swapChain = createSwapChain();
    }

    public boolean usingRenderDoc() {
        return curio.getApplicationProperties().hasArgument("renderdoc");
    }

    protected abstract void initContext();
    protected abstract Samplers createSamplers();
    protected abstract StorageAllocator createStorageAllocator();
    protected abstract SwapChain createSwapChain();

    public abstract boolean supportsMultithreading();

    public abstract void useBuffers(CommandBuffer commandBuffer, Buffer vertexBuffer, Buffer indexBuffer, int currentFrame, boolean useShort);

    public abstract Attachment createColorAttachment(int width, int height, int layers, Texture.Format format, RGBColor color);
    public abstract Attachment[] createSwapChainAttachments(Texture.Format format, RGBColor color);
    public abstract Attachment createDepthAttachment(int width, int height, int layers, Texture.Format format, RGBColor color);

    public abstract Buffer createBuffer(long size, int flags, String debugName);

    public abstract CommandPool createCommandPool(int familyIndex, boolean supportReset);

    public ComputePipeline createComputePipeline(String programName, StorageLayout layouts, int pushConstantsRange) {
        return createComputePipeline(programName, new StorageLayout[]{layouts}, pushConstantsRange);
    }
    public abstract ComputePipeline createComputePipeline(String programName, StorageLayout[] layouts, int pushConstantsRange);

    public abstract Fence createFence(boolean signaled);

    public abstract Pipeline createPipeline(Pipeline.PipelineBuilder builder);
    public abstract Pipeline createSwapChainPipeline(Pipeline.PipelineBuilder builder);

    public abstract Queue createPresentationQueue();
    public abstract Queue createGraphicsQueue();

    public abstract Semaphore createSemaphore();
    public abstract StorageLayout createStorageLayout(StorageLayout.Layout... layouts);
    public abstract SwapChain createSwapChain(int reqImages, boolean vsync);

    public Texture createTexture(Resource path) {
        return createTexture(new Bitmap(path));
    }

    public abstract Texture createTexture(Bitmap bitmap);
    public abstract Texture createTexture(int width, int height, Texture.Format format);
    public abstract Texture createTexture(int width, int height, int layers, Texture.Format format);

    public abstract RenderPassInput createRenderPassInput(RenderPassInput.VertexInput input);
    public abstract RenderingInfo createRenderingInfo(RenderingInfo renderingInfo);

    public static GraphicsContext getInstance(Curio curio, Backend backend) {
        if(INSTANCE == null) {
            INSTANCE = switch(backend) {
	            case OPENGL -> new OpenGLContext(curio);
	            case VULKAN -> new VulkanContext(curio);
                case OTHER -> throw new RuntimeException("Unsupported backend: " + backend);
            };
        }
        return INSTANCE;
    }

    public static GraphicsContext getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException("GraphicsContext has not been initialized");
        }
        return INSTANCE;
    }


    public Curio getCurio() {
        return curio;
    }
    public Window getWindow() {
        return curio.getWindow();
    }

    public enum Backend {

        OPENGL,
        VULKAN,
        OTHER

    }
}