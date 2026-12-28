package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.Vulkan2DTexture;
import net.ice.curio.library.vulkan.object.texture.Vulkan2DTextureArray;
import net.ice.heirloom.color.RGBColor;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.vulkan.VK10.*;

public class VkAttachment extends Attachment {

	private final int usage;

	public VkAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, boolean isDepthAttachment, RGBColor color, int usage) {
		this.usage = usage;

		super(context, width, height, layers, format, isDepthAttachment, color);
	}

	public static VkAttachment newColorAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, RGBColor color) {
		return new VkAttachment(context, width, height, layers, format, false, color, VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT | VK_IMAGE_USAGE_SAMPLED_BIT);
	}

//	public static VkAttachment[] newSwapChainAttachments(GraphicsContext context, Format format, RGBColor color) {
//		VkSwapChain swapChain = (VkSwapChain) context.swapChain;
//		int attCount = swapChain.getImageCount();
//		VkAttachment[] swapChainAttachments = new VkAttachment[attCount];
//
//		for (int i = 0; i < attCount; i++) {
//			swapChainAttachments[i] = new VkAttachment(
//					context,
//					swapChain.getSwapChainExtent().width(),
//					swapChain.getSwapChainExtent().height(),
//					i,
//					format,
//					false,
//					color,
//					true,
//					VK_IMAGE_USAGE_SAMPLED_BIT
//			);
//		}
//
//		return swapChainAttachments;
//	}

	public static VkAttachment newDepthAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, RGBColor color) {
		return new VkAttachment(context, width, height, layers, format, true, color, VK_IMAGE_USAGE_DEPTH_STENCIL_ATTACHMENT_BIT | VK_IMAGE_USAGE_SAMPLED_BIT);
	}

	@Override
	protected void imageBarrier(CommandBuffer commandBuffer) {
//		try(MemoryStack stack = MemoryStack.stackPush()) {
//			VkImageMemoryBarrier2.Buffer imageBarrier = VkImageMemoryBarrier2.calloc(1, stack)
//					.sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
//					.oldLayout(currentImageLayout)
//					.newLayout()
//
//		}
	}

	@Override
	protected Texture createAttachmentTexture(int width, int height, int layers, Texture.Format format) {
		if(layers > 1) {
			return Vulkan2DTextureArray.createEmptyTexture((VulkanContext) context, format, width, height, layers, usage);
		}
		return Vulkan2DTexture.createEmptyTexture((VulkanContext) context, format, width, height, usage);
	}

	@Override
	public Attachment recreate(int width, int height) {
		Attachment result = null;
		if(isDepthAttachment) {
			result = newDepthAttachment(context, width, height, layers, format, clearColor);
		}
		if(!isDepthAttachment) {
			result = newColorAttachment(context, width, height, layers, format, clearColor);
		}

		cleanup();
		return result;
	}

	@Override
	protected void cleanup() {
		getTexture().cleanup();
	}
}
