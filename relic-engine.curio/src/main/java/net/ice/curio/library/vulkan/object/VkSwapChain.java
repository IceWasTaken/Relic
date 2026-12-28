package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.Semaphore;
import net.ice.curio.graphics.SwapChain;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import net.ice.heirloom.math.Extent2D;
import org.joml.Vector2i;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.IntBuffer;
import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.KHRSurface.*;
import static org.lwjgl.vulkan.KHRSwapchain.*;
import static org.lwjgl.vulkan.VK10.*;

public class VkSwapChain extends SwapChain {

	private final int imageCount;
	private final long vkSwapChain;
	private final VkImageView[] imageViews;
	private final VkExtent2D swapChainExtent;

	private final VulkanContext context;

	public VkSwapChain(
			VulkanContext context,
			int requestedImages,
			boolean vysnc
	) {
		Logger.debug("Creating SwapChain");
		this.context = context;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkSurfaceCapabilitiesKHR surfaceCapabilities = context.getSurface().getSurfaceCapabilities();

			int requiredImages = calcImageCount(surfaceCapabilities, requestedImages);
			this.swapChainExtent = calcExtent(context, surfaceCapabilities);

			Surface.SurfaceFormat surfaceFormat = context.getSurface().getSurfaceFormat();
			VkSwapchainCreateInfoKHR swapchainCreateInfo = VkSwapchainCreateInfoKHR.calloc(stack)
					.sType$Default()
					.surface(context.getSurface().getVkSurface())
					.minImageCount(requiredImages)
					.imageFormat(surfaceFormat.imageFormat())
					.imageColorSpace(surfaceFormat.colorSpace())
					.imageExtent(swapChainExtent)
					.imageArrayLayers(1)
					.imageUsage(VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)
					.preTransform(surfaceCapabilities.currentTransform())
					.compositeAlpha(VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR)
					.clipped(true)
					.presentMode(vysnc ? VK_PRESENT_MODE_FIFO_KHR : VK_PRESENT_MODE_IMMEDIATE_KHR);

			LongBuffer lb = stack.mallocLong(1);

			checkVulkan(
					vkCreateSwapchainKHR(
							context.getDevice().getVkDevice(),
							swapchainCreateInfo,
							null,
							lb
					),
					"Failed to create swap chain"
			);

			this.vkSwapChain = lb.get(0);

			this.imageViews = createImageViews(stack, surfaceFormat.imageFormat());
			this.imageCount = imageViews.length;
		}
	}

	public boolean presentImage(Queue queue, Semaphore renderCompleteSemaphore, int index) {
		boolean shouldResize = false;

		VulkanQueue vulkanQueue = (VulkanQueue) queue;
		VkSemaphore vkSemaphore = (VkSemaphore) renderCompleteSemaphore;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkPresentInfoKHR present = VkPresentInfoKHR.calloc(stack)
					.sType$Default()
					.pWaitSemaphores(stack.longs(vkSemaphore.getVkSemaphore()))
					.swapchainCount(1)
					.pSwapchains(stack.longs(vkSwapChain))
					.pImageIndices(stack.ints(index));

			int code = vkQueuePresentKHR(vulkanQueue.getVkQueue(), present);

			switch(code) {
				case VK_ERROR_OUT_OF_DATE_KHR -> shouldResize = true;
				case VK_SUBOPTIMAL_KHR, VK_SUCCESS -> {}
				default -> throw new RuntimeException("Failed to acquire image: " + code);
			}
		}

		return shouldResize;
	}

	public int acquireNextImage(Semaphore imgSemaphore) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer ib = stack.mallocInt(1);

			VkSemaphore semaphore = (VkSemaphore) imgSemaphore;

			int code = vkAcquireNextImageKHR(
					context.getDevice().getVkDevice(),
					vkSwapChain,
					~0L,
					semaphore.getVkSemaphore(),
					0,
					ib
			);

			switch(code) {
				case VK_ERROR_OUT_OF_DATE_KHR -> {
					return -1;
				}
				case VK_SUBOPTIMAL_KHR, VK_SUCCESS -> {
					return ib.get(0);
				}
				default -> throw new RuntimeException("Failed to acquire image: " + code);
			}
		}
	}

	private int calcImageCount(VkSurfaceCapabilitiesKHR surfaceCapabilities, int requestedImages) {
		int maxImages = surfaceCapabilities.maxImageCount();
		int minImages = surfaceCapabilities.minImageCount();
		int result = minImages;

		if(maxImages != 0) {
			result = Math.min(requestedImages, maxImages);
		}

		result = Math.max(result, minImages);

		Logger.debug(
				"Requested {} images, got {} images. Surface capable of {} minImages, {} maxImages",
				requestedImages,
				result,
				minImages,
				maxImages
		);

		return result;
	}

	private VkExtent2D calcExtent(VulkanContext context, VkSurfaceCapabilitiesKHR surfaceCapabilities) {
		VkExtent2D result = VkExtent2D.calloc();
		if(surfaceCapabilities.currentExtent().width() == 0xFFFF_FFFF) {
			//undefined
			Vector2i framebufferSize = context.getCurio().getWindow().getWindowSize();

			int width = Math.min(framebufferSize.x, surfaceCapabilities.maxImageExtent().width());
			width = Math.max(width, surfaceCapabilities.minImageExtent().width());

			int height = Math.min(framebufferSize.y, surfaceCapabilities.maxImageExtent().height());
			height = Math.max(height, surfaceCapabilities.minImageExtent().height());

			result.width(width);
			result.height(height);
		} else {
			result.set(surfaceCapabilities.currentExtent());
		}

		return result;
	}

	private VkImageView[] createImageViews(MemoryStack stack, int format) {
		IntBuffer ib = stack.mallocInt(1);

		checkVulkan(
				vkGetSwapchainImagesKHR(
						context.getDevice().getVkDevice(),
						vkSwapChain,
						ib,
						null
				), "Failed to enumerate SwapChain images"
		);

		int imageCount = ib.get(0);
		LongBuffer scImages = stack.mallocLong(imageCount);

		checkVulkan(
				vkGetSwapchainImagesKHR(
						context.getDevice().getVkDevice(),
						vkSwapChain,
						ib,
						scImages
				), "Failed to enumerate SwapChain images"
		);

		VkImageView[] result = new VkImageView[imageCount];
		VulkanTexture.VulkanTextureContext ctx = new VulkanTexture.VulkanTextureContext(VK_IMAGE_VIEW_TYPE_2D, 1, format);

		for (int i = 0; i < imageCount; i++) {
			result[i] = new VkImageView(context, scImages.get(i), ctx, VK_IMAGE_ASPECT_COLOR_BIT);
		}

		return result;
	}

	public int getImageCount() {
		return imageCount;
	}

	public VkImageView[] getImageViews() {
		return imageViews;
	}

	public VkExtent2D getSwapChainExtent() {
		return swapChainExtent;
	}

	@Override
	public Extent2D getSize() {
		return new Extent2D(swapChainExtent.width(), swapChainExtent.height());
	}
}
