package net.ice.curio.library.vulkan.object.texture;

import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.VkImageView;
import net.ice.curio.library.vulkan.object.VkSwapChain;
import net.ice.curio.library.vulkan.object.VulkanCommandBuffer;
import net.ice.curio.library.vulkan.object.VulkanImage;
import net.ice.heirloom.math.Extent2D;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.ByteBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.getFormat;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_ASPECT_COLOR_BIT;
import static org.lwjgl.vulkan.VK13.*;


public abstract class VulkanTexture extends Texture {

	protected final VulkanImage vkImage;
	protected final VkImageView imageView;
	protected Buffer stagingBuffer;
	private boolean transitioned;

	protected final int usage;

	public abstract int getImageType();
	public abstract int getLayerCount();

    public VulkanTexture(
			VulkanContext context,
			Bitmap bitmap,
			Format format,
			boolean useMipmaps,
			int layers,
			int usage
	) {
        super(context, bitmap);

		this.usage = usage;

		if(bitmap.getData() != null) {
			createStagingBuffer(bitmap.getData());
		}

		VulkanTextureContext ctx = new VulkanTextureContext(getImageType(), getLayerCount(), getFormat(format));
		this.vkImage = new VulkanImage(context, bitmap, useMipmaps, ctx, layers, usage);
		this.imageView = new VkImageView(context, vkImage, ctx);

    }

	public VulkanTexture(VulkanContext context, int i) {
		Extent2D scExtent = context.swapChain.getSize();

		super(context, new Bitmap(scExtent.width(), scExtent.height(), 4, null));

		VkSwapChain swapChain = (VkSwapChain) context.swapChain;

		this.vkImage = null;
		this.usage = 0;
		this.imageView = swapChain.getImageViews()[i];
	}

	@Override
	public void init(CommandBuffer commandBuffer) {
		VulkanCommandBuffer vkCommandBuffer = (VulkanCommandBuffer) commandBuffer;
		if(stagingBuffer != null && !transitioned) {
			transitioned = true;
			try(MemoryStack stack = MemoryStack.stackPush()) {
				//RECORD TRANSITION
				VkImageMemoryBarrier2.Buffer imageMemoryBarrier = VkImageMemoryBarrier2.calloc(1, stack)
						.sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
						.oldLayout(VK_IMAGE_LAYOUT_UNDEFINED)
						.newLayout(VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL)
						.srcStageMask(VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT)
						.dstStageMask(VK_PIPELINE_STAGE_TRANSFER_BIT)
						.srcAccessMask(0)
						.dstAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
						.subresourceRange(it -> it
								.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
								.baseMipLevel(0)
								.levelCount(vkImage.getMipmapLevels())
								.baseArrayLayer(0)
								.layerCount(1))
						.image(vkImage.getVkImage());

				VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
						.pImageMemoryBarriers(imageMemoryBarrier);

				commandBuffer.pipelineBarrier(dependencyInfo);

				//RECORD COPY
				VkBufferImageCopy.Buffer region = VkBufferImageCopy.calloc(1, stack)
						.bufferOffset(0)
						.bufferRowLength(0)
						.bufferImageHeight(0)
						.imageSubresource(sr ->
								sr.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT).mipLevel(0).baseArrayLayer(0).layerCount(1)
						)
						.imageOffset(off -> off.x(0).y(0).z(0))
						.imageExtent(ex -> ex.width(width).height(height).depth(1));

				vkCmdCopyBufferToImage(vkCommandBuffer.getVkCommandBuffer(), stagingBuffer.getHandle(), vkImage.getVkImage(), VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, region);

				//GENERATE MIP MAPS

				VkImageSubresourceRange subresourceRange = VkImageSubresourceRange.calloc(stack)
						.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
						.baseArrayLayer(0)
						.levelCount(1)
						.layerCount(1);

				VkImageMemoryBarrier2.Buffer barrier = VkImageMemoryBarrier2.calloc(1, stack)
						.sType$Default()
						.image(vkImage.getVkImage())
						.srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
						.dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
						.subresourceRange(subresourceRange);

				dependencyInfo = VkDependencyInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
						.pImageMemoryBarriers(barrier);

				int mipmapWidth = width;
				int mipmapHeight = height;
				int levels = vkImage.getMipmapLevels();

				for (int i = 1; i < levels; i++) {
					subresourceRange.baseMipLevel(i - 1);
					barrier.subresourceRange(subresourceRange)
							.oldLayout(VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL)
							.newLayout(VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL)
							.srcStageMask(VK_PIPELINE_STAGE_TRANSFER_BIT)
							.dstStageMask(VK_PIPELINE_STAGE_TRANSFER_BIT)
							.srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
							.dstAccessMask(VK_ACCESS_TRANSFER_READ_BIT);

					commandBuffer.pipelineBarrier(dependencyInfo);

					int auxi = i;
					VkOffset3D srcOffset0 = VkOffset3D.calloc(stack).x(0).y(0).z(0);
					VkOffset3D srcOffset1 = VkOffset3D.calloc(stack).x(mipmapWidth).y(mipmapHeight).z(1);
					VkOffset3D dstOffset0 = VkOffset3D.calloc(stack).x(0).y(0).z(0);
					VkOffset3D dstOffset1 = VkOffset3D.calloc(stack).x(mipmapWidth > 1 ? mipmapWidth / 2 : 1).y(mipmapHeight > 1 ? mipmapHeight / 2 : 1).z(1);

					VkImageBlit.Buffer blit = VkImageBlit.calloc(1, stack)
							.srcOffsets(0, srcOffset0)
							.srcOffsets(1, srcOffset1)
							.srcSubresource(it -> it
									.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
									.mipLevel(auxi - 1)
									.baseArrayLayer(0)
									.layerCount(1))
							.dstOffsets(0, dstOffset0)
							.dstOffsets(1, dstOffset1)
							.dstSubresource(it -> it
									.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
									.mipLevel(auxi)
									.baseArrayLayer(0)
									.layerCount(1));

					vkCmdBlitImage(((VulkanCommandBuffer) commandBuffer).getVkCommandBuffer(),
							vkImage.getVkImage(), VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
							vkImage.getVkImage(), VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
							blit, VK_FILTER_LINEAR);

					barrier.oldLayout(VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL)
							.newLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL)
							.srcAccessMask(VK_ACCESS_TRANSFER_READ_BIT)
							.dstAccessMask(VK_ACCESS_SHADER_READ_BIT);

					barrier.srcStageMask(VK_PIPELINE_STAGE_TRANSFER_BIT)
							.dstStageMask(VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT);

					vkCmdPipelineBarrier2(((VulkanCommandBuffer) commandBuffer).getVkCommandBuffer(), dependencyInfo);

					if (mipmapWidth > 1) mipmapWidth /= 2;
					if (mipmapHeight > 1) mipmapHeight /= 2;
				}

				barrier.subresourceRange(it -> it
								.baseMipLevel(levels - 1))
						.oldLayout(VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL)
						.newLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL)
						.srcStageMask(VK_PIPELINE_STAGE_TRANSFER_BIT)
						.dstStageMask(VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT)
						.srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
						.dstAccessMask(VK_ACCESS_SHADER_READ_BIT);

				vkCmdPipelineBarrier2(((VulkanCommandBuffer) commandBuffer).getVkCommandBuffer(), dependencyInfo);
			}
		}
	}

	@Override
	public void cleanupBuffer() {
		if(stagingBuffer != null) {
			stagingBuffer.cleanup();
			stagingBuffer = null;
		}
	}

	@Override
    public long getHandle() {
        return imageView.getVkImageView();
    }

    @Override
    public void cleanup() {
		imageView.cleanup();
		image.cleanup();
    }

	private void createStagingBuffer(ByteBuffer imgData) {
		int size = imgData.remaining();

		this.stagingBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferSrcBuffer()
				.memoryUsageAuto()
				.sequentialWrite()
				.hostVisible()
				.allocate(size);

		ByteBuffer mapping = stagingBuffer.map(0);
		mapping.put(imgData);
		mapping.flip();
		stagingBuffer.unmap();
	}

	public VulkanImage getVkImage() {
		return vkImage;
	}

	public VkImageView getImageView() {
		return imageView;
	}

	public record VulkanTextureContext(int imageType, int layerCount, int format) {

	}
}
