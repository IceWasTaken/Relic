package net.ice.curio.library.vulkan.object;

import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.*;
import static org.lwjgl.vulkan.VK10.*;

public class VkImageView {

	private final int aspectMask;
	private final VulkanImage vkImage;
	private final long vkImageView;
	private final long vkImageHandle;
	private final boolean isDepthImage;

	public VkImageView(VulkanContext context, VulkanImage image, VulkanTexture.VulkanTextureContext ctx) {
		this.vkImage = image;
		this.aspectMask = ctx.format() == VK_FORMAT_D32_SFLOAT ? VK_IMAGE_ASPECT_DEPTH_BIT : VK_IMAGE_ASPECT_COLOR_BIT;
		this.isDepthImage = ctx.format() == VK_FORMAT_D32_SFLOAT;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			LongBuffer lb = stack.mallocLong(1);

			VkImageViewCreateInfo viewCreateInfo = VkImageViewCreateInfo.calloc(stack)
					.sType$Default()
					.image(image.getVkImage())
					.viewType(ctx.layerCount() > 1 ? VK_IMAGE_VIEW_TYPE_2D_ARRAY : VK_IMAGE_VIEW_TYPE_2D)
					.format(ctx.format())
					.subresourceRange(sr -> sr
							.aspectMask(ctx.format() == VK_FORMAT_D32_SFLOAT ? VK_IMAGE_ASPECT_DEPTH_BIT : VK_IMAGE_ASPECT_COLOR_BIT)
							.baseMipLevel(0)
							.levelCount(image.getMipmapLevels())
							.baseArrayLayer(0)
							.layerCount(ctx.layerCount())
					);

			checkVulkan(context.getDevice().createImageView(viewCreateInfo, lb), "Failed to create image view");
			vkImageView	= lb.get(0);
		}

		this.vkImageHandle = vkImage.getVkImage();
	}

	public VkImageView(VulkanContext context, long image, VulkanTexture.VulkanTextureContext ctx, int aspectMask) {
		this.vkImage = null;
		this.aspectMask = aspectMask;
		this.isDepthImage = aspectMask == VK_IMAGE_ASPECT_DEPTH_BIT;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			LongBuffer lb = stack.mallocLong(1);

			int imgType = ctx.imageType();
			if(ctx.imageType() == VK_IMAGE_TYPE_2D && ctx.layerCount() > 1) {
				imgType = VK_IMAGE_VIEW_TYPE_2D_ARRAY;
			}

			VkImageViewCreateInfo viewCreateInfo = VkImageViewCreateInfo.calloc(stack)
					.sType$Default()
					.image(image)
					.viewType(imgType)
					.format(ctx.format())
					.subresourceRange(sr -> sr
							.aspectMask(aspectMask)
							.baseMipLevel(0)
							.levelCount(1)
							.baseArrayLayer(0)
							.layerCount(ctx.layerCount())
					);

			checkVulkan(context.getDevice().createImageView(viewCreateInfo, lb), "Failed to create image view");
			vkImageView	= lb.get(0);
		}

		this.vkImageHandle = image;
	}

	public VkRenderingAttachmentInfo createAttachmentInfo(int layout, int loadOp, int storeOp, VkClearValue clearValue) {
		return VkRenderingAttachmentInfo.calloc()
				.sType$Default()
				.imageView(vkImageView)
				.imageLayout(layout)
				.loadOp(loadOp)
				.storeOp(storeOp)
				.clearValue(clearValue);
	}

	public void cleanup() {

	}

	public boolean isDepthImage() {
		return isDepthImage;
	}

	public long getVkImage() {
		return vkImageHandle;
	}

	public long getVkImageView() {
		return vkImageView;
	}
}
