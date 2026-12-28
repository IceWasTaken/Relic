package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.VK10.*;


public class VkCommandPool extends CommandPool {

    private final long handle;
    private final VulkanContext context;

    public VkCommandPool(VulkanContext context, int queueFamilyIndex, boolean supportReset) {
        this.context = context;
        Logger.info("Creating command pool");

        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandPoolCreateInfo commandPoolCreateInfo = VkCommandPoolCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO)
                    .queueFamilyIndex(queueFamilyIndex)
                    .flags(supportReset ? VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT : 0);

            LongBuffer longBuffer = stack.mallocLong(1);

            checkVulkan(
                    context.getDevice().createCommandPool(commandPoolCreateInfo, longBuffer),
                    "Failed to create command pool"
            );

            this.handle = longBuffer.get(0);
        }
    }

    public void cleanup(VkDevice device) {
        Logger.info("Destroying pool");
        vkDestroyCommandPool(device, handle, null);
    }

    public VkCommandBufferAllocateInfo allocateCommandBuffer(MemoryStack stack) {
        return VkCommandBufferAllocateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO)
                .commandPool(handle);
    }

    @Override
    public void reset() {
        vkResetCommandPool(context.getDevice().getVkDevice(), handle, 0);
    }

    @Override
    public VulkanCommandBuffer createPrimaryCommandBuffer() {
        return new VulkanCommandBuffer(context, this, true, false);
    }

    @Override
    public VulkanCommandBuffer createSecondaryCommandBuffer() {
        return new VulkanCommandBuffer(context, this, false, false);
    }

    @Override
    public VulkanCommandBuffer createOneTimePrimaryCommandBuffer() {
        return new VulkanCommandBuffer(context, this, true, true);
    }

    @Override
    public VulkanCommandBuffer createOneTimeSecondaryCommandBuffer() {
        return new VulkanCommandBuffer(context, this, false, true);
    }

    public long getHandle() {
        return handle;
    }

    @Override
    public VkCommandPool setName(String name) {
        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
                    .objectType(VK_OBJECT_TYPE_COMMAND_POOL)
                    .objectHandle(handle)
                    .pObjectName(stack.UTF8(name));

            context.getDevice().setObjectName(nameInfo);
        }

        return this;
    }
}
