package net.ice.curio.library.vulkan;

import net.ice.curio.Curio;
import net.ice.curio.graphics.*;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.*;
import net.ice.curio.graphics.object.pipeline.ComputePipeline;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.object.*;
import net.ice.curio.library.vulkan.object.Surface;
import net.ice.curio.library.vulkan.object.DescriptorSetAllocator;
import net.ice.curio.library.vulkan.object.structure.VulkanRenderingInfo;
import net.ice.curio.library.vulkan.object.texture.Vulkan2DTexture;
import net.ice.curio.library.vulkan.object.texture.Vulkan2DTextureArray;
import net.ice.curio.window.Window;
import net.ice.heirloom.color.RGBColor;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.vulkan.VK10.*;

public class VulkanContext extends GraphicsContext {

    public static final int SWAPCHAIN_REQUESTED_IMAGES = 3;

    private Instance instance;
    private PhysicalDevice physicalDevice;
    private Device device;
    private VkPipelineCache pipelineCache;
    private MemoryAllocator VMAInstance;
    private DescriptorSetAllocator descriptorSetAllocator;
    private Surface surface;

    public VulkanContext(Curio curio) {
        super(curio, GraphicsContext.Backend.VULKAN);
    }

    @Override
    public void initContext() {
        this.instance = new Instance(this);
        this.physicalDevice = PhysicalDevice.pickDevice(this);
        this.device = new Device(this);
        this.surface = new Surface(this);
        this.pipelineCache = new VkPipelineCache(this);
        this.descriptorSetAllocator = new DescriptorSetAllocator(this);
        this.VMAInstance = new MemoryAllocator(this);
    }

    @Override
    protected SwapChain createSwapChain() {
        return new VkSwapChain(this, SWAPCHAIN_REQUESTED_IMAGES, false);
    }

    @Override
    public boolean supportsMultithreading() {
        return true;
    }

    @Override
    public Attachment createColorAttachment(int width, int height, int layers, Texture.Format format, RGBColor color) {
        return VkAttachment.newColorAttachment(this, width, height, layers, format, color);
    }

    @Override
    public Attachment[] createSwapChainAttachments(Texture.Format format, RGBColor color) {
        return VkSwapChainAttachment.newSwapChainAttachments(this, format, color);
    }

    @Override
    public Attachment createDepthAttachment(int width, int height, int layers, Texture.Format format, RGBColor color) {
        return VkAttachment.newDepthAttachment(this, width, height, layers, format, color);
    }

    @Override
    public Buffer createBuffer(long size, int flags, String debugName) {
        return new VulkanBuffer(this, size, flags, debugName);
    }

    @Override
    public CommandPool createCommandPool(int familyIndex, boolean supportReset) {
        return new VkCommandPool(this, familyIndex, supportReset);
    }

    @Override
    public ComputePipeline createComputePipeline(String programName, StorageLayout[] layouts, int pushConstantsRange) {
        return new VkComputePipeline(this, programName, layouts, pushConstantsRange);
    }

    @Override
    public Fence createFence(boolean signaled) {
        return new VkFence(this, signaled);
    }

    @Override
    public Pipeline createPipeline(Pipeline.PipelineBuilder pipelineBuilder) {
        return new VkPipeline(this, pipelineBuilder);
    }

    @Override
    public Pipeline createSwapChainPipeline(Pipeline.PipelineBuilder pipelineBuilder) {
        return new VkSwapChainPipeline(this, pipelineBuilder);
    }

    @Override
    public Queue createPresentationQueue() {
        return new VulkanQueue.PresentationQueue(this, 0);
    }

    @Override
    public Queue createGraphicsQueue() {
        return new VulkanQueue.GraphicsEnabledQueue(this, 0);
    }

    @Override
    public Semaphore createSemaphore() {
        return new VkSemaphore(this);
    }

    @Override
    public StorageLayout createStorageLayout(StorageLayout.Layout... layouts) {
        return new DescriptorSetLayout(this, layouts);
    }

    @Override
    public SwapChain createSwapChain(int reqImages, boolean vsync) {
        return new VkSwapChain(this, reqImages, vsync);
    }

    @Override
    public Texture createTexture(Bitmap bitmap) {
        return Vulkan2DTexture.createTextureWithMipmaps(this, bitmap, Texture.Format.RGBA8, VK_IMAGE_USAGE_TRANSFER_SRC_BIT | VK_IMAGE_USAGE_TRANSFER_DST_BIT | VK_IMAGE_USAGE_SAMPLED_BIT);
    }

    @Override
    public Texture createTexture(int width, int height, Texture.Format format) {
        return Vulkan2DTexture.createEmptyTexture(this, format, width, height, VK_IMAGE_USAGE_TRANSFER_SRC_BIT | VK_IMAGE_USAGE_TRANSFER_DST_BIT | VK_IMAGE_USAGE_SAMPLED_BIT);
    }

    @Override
    public Texture createTexture(int width, int height, int layers, Texture.Format format) {
        if(layers > 1){
            return Vulkan2DTextureArray.createEmptyTexture(this, format, width, height, layers, 0);
        } else {
            return Vulkan2DTexture.createEmptyTexture(this, format, width, height, 0);
        }
    }

    @Override
    public RenderPassInput createRenderPassInput(RenderPassInput.VertexInput input) {
        return new VkRenderPassInput(this, input);
    }

    @Override
    public RenderingInfo createRenderingInfo(RenderingInfo renderingInfo) {
        try(MemoryStack stack = MemoryStack.stackPush()) {
            return new VulkanRenderingInfo(stack, renderingInfo);
        }
    }

    @Override
    protected Samplers createSamplers() {
        return new VkSamplers(this);
    }

    @Override
    protected StorageAllocator createStorageAllocator() {
        return new DescriptorSetAllocator(this);
    }

    @Override
    public void setupWindowAttributes(Window window) {

    }

    @Override
    public void useBuffers(CommandBuffer commandBuffer, Buffer vertexBuffer, Buffer indexBuffer, int currentFrame, boolean useShort) {
        commandBuffer.bindVertexBuffer(0, new Buffer[]{vertexBuffer});
        commandBuffer.bindIndexBuffer(indexBuffer, false);
    }

    public Instance getVkInstance() {
        return instance;
    }
    public PhysicalDevice getPhysicalDevice() {
        return physicalDevice;
    }
    public Device getDevice() {
        return device;
    }

    public MemoryAllocator getVMAInstance() {
        return VMAInstance;
    }

    public Surface getSurface() {
        return surface;
    }

    public VkPipelineCache getPipelineCache() {
        return pipelineCache;
    }
}
