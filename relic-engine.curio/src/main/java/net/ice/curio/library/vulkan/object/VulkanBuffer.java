package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.vulkan.VkBufferCreateInfo;
import org.lwjgl.vulkan.VkBufferDeviceAddressInfo;
import org.lwjgl.vulkan.VkDebugUtilsObjectNameInfoEXT;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;

import static net.ice.curio.graphics.object.resource.Buffer.BufferAllocator.*;
import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.util.vma.Vma.*;
import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK12.VK_BUFFER_USAGE_SHADER_DEVICE_ADDRESS_BIT;
import static org.lwjgl.vulkan.VK12.vkGetBufferDeviceAddress;

public final class VulkanBuffer extends Buffer {

	private final long allocation;
	private final long buffer;
	private final PointerBuffer pointer;
	private final long requestedSize;

	private final int bufferUsage;
	private final int vmaUsage;
	private final int vmaFlags;
	private final int reqFlags;

	private long address;

	private ByteBuffer mappedMemory;

    public VulkanBuffer(VulkanContext context, long size, int flags, String debugName) {
	    super(context, size, flags, debugName);

		this.bufferUsage = getBufferUsage();
		this.vmaUsage = getVmaUsage();
		this.vmaFlags = getVmaFlags();
		this.reqFlags = getReqFlags();

		this.requestedSize = size;
		this.mappedMemory = null;

        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkBufferCreateInfo vkBufferCreateInfo = VkBufferCreateInfo.calloc(stack)
                    .sType$Default()
                    .size(size)
                    .usage(bufferUsage)
                    .sharingMode(VK_SHARING_MODE_EXCLUSIVE);

            VmaAllocationCreateInfo allocationCreateInfo = VmaAllocationCreateInfo.calloc(stack)
                    .usage(vmaUsage)
					.flags(vmaFlags)
					.requiredFlags(reqFlags);

			PointerBuffer allocation = stack.callocPointer(1);
			LongBuffer lb = stack.mallocLong(1);
			checkVulkan(
					vmaCreateBuffer(context.getVMAInstance().getVmaHandle(), vkBufferCreateInfo, allocationCreateInfo, lb, allocation, null),
					"Failed to create buffer"
			);

			this.buffer = lb.get(0);
			this.allocation = allocation.get(0);
			pointer = MemoryUtil.memAllocPointer(1);
			if((bufferUsage & VK_BUFFER_USAGE_SHADER_DEVICE_ADDRESS_BIT) > 0) {
				this.address = getAddress();
			}

			VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
					.objectType(VK_OBJECT_TYPE_BUFFER)
					.objectHandle(getHandle())
					.pObjectName(stack.UTF8(debugName));

			context.getDevice().setObjectName(nameInfo);
        }
    }

	@Override
	public long getAddress() {
		long addr;
		try(MemoryStack stack = MemoryStack.stackPush()) {
			addr = vkGetBufferDeviceAddress(((VulkanContext) context).getDevice().getVkDevice(), VkBufferDeviceAddressInfo.calloc(stack).sType$Default().buffer(buffer));
		}
		return addr;
	}


	private int getBufferUsage() {
		int usage = 0;
		if((flags & FLAG_USAGE_TRANSFER_SOURCE) != 0) usage = usage | VK_BUFFER_USAGE_TRANSFER_SRC_BIT;
		if((flags & FLAG_USAGE_TRANSFER_DESTINATION) != 0) usage = usage | VK_BUFFER_USAGE_TRANSFER_DST_BIT;
		if((flags & FLAG_USAGE_UNIFORM_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT;
		if((flags & FLAG_USAGE_STORAGE_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_STORAGE_BUFFER_BIT;
		if((flags & FLAG_USAGE_VERTEX_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_VERTEX_BUFFER_BIT;
		if((flags & FLAG_USAGE_INDEX_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_INDEX_BUFFER_BIT;
		if((flags & FLAG_USAGE_INDIRECT_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_INDIRECT_BUFFER_BIT;
		if((flags & FLAG_USAGE_INDIRECT_BUFFER) != 0) usage = usage | VK_BUFFER_USAGE_INDIRECT_BUFFER_BIT;
		if((flags & FLAG_USAGE_SHADER_DEVICE_ADDRESS) != 0) usage = usage | VK_BUFFER_USAGE_SHADER_DEVICE_ADDRESS_BIT;

		return usage;
	}

	private int getVmaUsage() {
		int flag = 0;

		if(((flags & MEMORY_USAGE_AUTO) != 0)) flag = flag | VMA_MEMORY_USAGE_AUTO;
		if(((flags & MEMORY_USAGE_AUTO_PREFER_DEVICE) != 0)) flag = flag | VMA_MEMORY_USAGE_AUTO_PREFER_DEVICE;

		return flag;
	}

	private int getVmaFlags() {
		int flag = 0;

		if(((flags & SEQUENTIAL_WRITE) != 0)) flag = flag | VMA_ALLOCATION_CREATE_HOST_ACCESS_SEQUENTIAL_WRITE_BIT;
		//if(((flags & ALLOCATION_CREATE_MAPPED) != 0))  flag = flag | VMA_ALLOCATION_CREATE_MAPPED_BIT;

		return flag;
	}

	private int getReqFlags() {
		int flag = 0;

		if(((flags & HOST_VISIBLE) != 0)) flag = flag | VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT;

		return flag;
	}


	@Override
	public ByteBuffer map(long offset) {
		VulkanContext vkContext = (VulkanContext) context;
		if(mappedMemory == null) {
			checkVulkan(vmaMapMemory(vkContext.getVMAInstance().getVmaHandle(), allocation, pointer), "Failed to map buffer");
			mappedMemory = MemoryUtil.memByteBuffer(pointer.get(0), (int) requestedSize);
		}
		return mappedMemory;
	}

	@Override
	public void unmap() {
		VulkanContext vkContext = (VulkanContext) context;
		if(mappedMemory != null) {
			vmaUnmapMemory(vkContext.getVMAInstance().getVmaHandle(), allocation);
			mappedMemory = null;
		}
	}

	@Override
	public void cleanup() {
		VulkanContext vkContext = (VulkanContext) context;

		MemoryUtil.memFree(pointer);
		unmap();
		vmaDestroyBuffer(vkContext.getVMAInstance().getVmaHandle(), buffer, allocation);
	}

	@Override
	public void flush() {
		VulkanContext vkContext = (VulkanContext) context;

		vmaFlushAllocation(vkContext.getVMAInstance().getVmaHandle(), allocation, 0, VK_WHOLE_SIZE);
	}

	@Override
	protected ByteBuffer getMapping() {
		return mappedMemory;
	}

	@Override
	public long getHandle() {
		return buffer;
	}
}
