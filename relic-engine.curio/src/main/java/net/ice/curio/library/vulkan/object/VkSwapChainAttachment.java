package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.Vulkan2DTexture;
import net.ice.heirloom.color.RGBColor;

public class VkSwapChainAttachment extends Attachment {

	public VkSwapChainAttachment(GraphicsContext context, int width, int height, int idx, Texture.Format format, boolean isDepthAttachment, RGBColor clearColor) {
		super(context, width, height, 1, format, isDepthAttachment, clearColor, true);

		this.texture = Vulkan2DTexture.createSwapChainTexture((VulkanContext) context, idx);
	}

	public static VkSwapChainAttachment[] newSwapChainAttachments(VulkanContext context, Texture.Format format, RGBColor color) {
		VkSwapChain swapChain = (VkSwapChain) context.swapChain;
		int count = swapChain.getImageCount();

		VkSwapChainAttachment[] result = new VkSwapChainAttachment[count];

		for (int i = 0; i < count; i++) {
			result[i] = new VkSwapChainAttachment(
					context,
					swapChain.getSwapChainExtent().width(),
					swapChain.getSwapChainExtent().height(),
					i,
					format,
					false,
					color
			);
		}

		return result;
	}

	@Override
	protected void imageBarrier(CommandBuffer commandBuffer) {

	}

	@Override
	protected Texture createAttachmentTexture(int width, int height, int layers, Texture.Format format) {
		return null;
	}

	@Override
	public Attachment recreate(int newWidth, int newHeight) {
		return null;
	}

	@Override
	protected void cleanup() {

	}
}
