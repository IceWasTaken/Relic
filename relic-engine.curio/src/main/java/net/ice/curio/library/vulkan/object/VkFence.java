package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkFenceCreateInfo;

import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;

public class VkFence extends Fence {

    private final long fenceHandle;
    private final VulkanContext context;

    public VkFence(VulkanContext context, boolean signaled) {
        super(signaled);
        this.context = context;
        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkFenceCreateInfo createInfo = VkFenceCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_FENCE_CREATE_INFO)
                    .flags(signaled ? VK_FENCE_CREATE_SIGNALED_BIT : 0);

            LongBuffer buffer = stack.mallocLong(1);
            checkVulkan(vkCreateFence(context.getDevice().getVkDevice(), createInfo, null, buffer), "Failed to create fence");
            fenceHandle = buffer.get(0);
        }
    }

    @Override
    public void waitSync() {
        vkWaitForFences(context.getDevice().getVkDevice(), fenceHandle, true, Long.MAX_VALUE);
    }

    @Override
    public void sync() {
        vkResetFences(context.getDevice().getVkDevice(), fenceHandle);

    }

    @Override
    public void destroy() {
        vkDestroyFence(context.getDevice().getVkDevice(), fenceHandle, null);
    }

    @Override
    public long getHandle() {
        return fenceHandle;
    }
}
