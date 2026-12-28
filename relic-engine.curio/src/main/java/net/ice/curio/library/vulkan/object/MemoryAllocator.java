package net.ice.curio.library.vulkan.object;

import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.util.vma.VmaAllocatorCreateInfo;
import org.lwjgl.util.vma.VmaVulkanFunctions;
import org.lwjgl.vulkan.VkImageCreateInfo;

import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.util.vma.Vma.*;
import static org.lwjgl.vulkan.VK13.VK_API_VERSION_1_3;

public class MemoryAllocator {

	private final long vmaHandle;

	public MemoryAllocator(VulkanContext context) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			PointerBuffer alloc = stack.mallocPointer(1);

			VmaVulkanFunctions vmaVulkanFunctions = VmaVulkanFunctions.calloc(stack)
					.set(
							context.getVkInstance().getVkInstance(),
							context.getDevice().getVkDevice()
					);

			VmaAllocatorCreateInfo createInfo = VmaAllocatorCreateInfo.calloc(stack)
					.flags(VMA_ALLOCATOR_CREATE_BUFFER_DEVICE_ADDRESS_BIT)
					.instance(context.getVkInstance().getVkInstance())
					.vulkanApiVersion(VK_API_VERSION_1_3)
					.device(context.getDevice().getVkDevice())
					.physicalDevice(context.getPhysicalDevice().getVkPhysicalDevice())
					.pVulkanFunctions(vmaVulkanFunctions);

			checkVulkan(vmaCreateAllocator(createInfo, alloc), "Failed to create VMA allocator");

			this.vmaHandle = alloc.get(0);
		}
	}

	public int createImage(
			VkImageCreateInfo imageCreateInfo,
			VmaAllocationCreateInfo allocationCreateInfo,
			LongBuffer image,
			PointerBuffer allocation
	) {
		return vmaCreateImage(vmaHandle, imageCreateInfo, allocationCreateInfo, image, allocation, null);
	}

	long getVmaHandle() {
		return vmaHandle;
	}
}
