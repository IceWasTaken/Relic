package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.Semaphore;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.IntBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceSupportKHR;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_SEMAPHORE_SUBMIT_INFO;
import static org.lwjgl.vulkan.VK13.vkQueueSubmit2;

public class VulkanQueue extends Queue {

    private final int queueFamilyIndex;
    private final VkQueue vkQueue;

    public VulkanQueue(VulkanContext context, int queueFamilyIndex, int queueIndex) {
        Logger.info("Creating new queue");

        this.queueFamilyIndex = queueFamilyIndex;
        try(MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer queueBuffer = stack.mallocPointer(1);
            vkGetDeviceQueue(context.getDevice().getVkDevice(), queueFamilyIndex, queueIndex, queueBuffer);
            long queue = queueBuffer.get(0);
            this.vkQueue = new VkQueue(queue, context.getDevice().getVkDevice());
        }
    }

    @Override
    public void submit(
			CommandBuffer commandBuffer,
            Semaphore.SemaphoreSubmitInfo waitSemaphores,
            Semaphore.SemaphoreSubmitInfo signalSemaphores,
			Fence fence
    ) {
        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferSubmitInfo.Buffer bufferSubmitInfo = ((VulkanCommandBuffer) commandBuffer).createSubmitInfo(stack);

            VkSemaphoreSubmitInfo.Buffer signalSemaphoresSubmitInfo = null;
            if(signalSemaphores != null) {
                signalSemaphoresSubmitInfo = VkSemaphoreSubmitInfo.calloc(1, stack)
                        .sType(VK_STRUCTURE_TYPE_SEMAPHORE_SUBMIT_INFO)
                        .stageMask(signalSemaphores.stageMask())
                        .semaphore(signalSemaphores.semaphore());
            }

            VkSubmitInfo2.Buffer submitInfo = VkSubmitInfo2.calloc(1, stack)
                    .sType$Default()
                    .pCommandBufferInfos(bufferSubmitInfo)
                    .pSignalSemaphoreInfos(signalSemaphoresSubmitInfo);
            if(waitSemaphores != null) {
                VkSemaphoreSubmitInfo.Buffer waitSemaphoresInfo = VkSemaphoreSubmitInfo.calloc(1, stack)
                        .sType(VK_STRUCTURE_TYPE_SEMAPHORE_SUBMIT_INFO)
                        .stageMask(waitSemaphores.stageMask())
                        .semaphore(waitSemaphores.semaphore());

                submitInfo.pWaitSemaphoreInfos(waitSemaphoresInfo);
            }
            checkVulkan(vkQueueSubmit2(vkQueue, submitInfo, fence != null ? fence.getHandle() : VK_NULL_HANDLE), "Failed to submit commands to queue");
        }
    }

    @Override
    public void waitIdle() {
        checkVulkan(vkQueueWaitIdle(vkQueue), "Queue failed to wait idle");
    }

    public int getQueueFamilyIndex() {
        return queueFamilyIndex;
    }

    public static class GraphicsEnabledQueue extends VulkanQueue {

        public GraphicsEnabledQueue(VulkanContext context, int queueIndex) {
	        super(context, getQueueFamilyIndex(context), queueIndex);
		}

        private static int getQueueFamilyIndex(VulkanContext context) {
            int i = 0;
            for(VkQueueFamilyProperties properties : context.getPhysicalDevice().getVkQueueFamilyProperties()) {
                if((properties.queueFlags() & VK_QUEUE_GRAPHICS_BIT) != 0) {
                    return i;
                }
                i++;
            }

            throw new RuntimeException("Failed to get graphics-enabled queue family index");
        }
    }

    public static class PresentationQueue extends VulkanQueue {

        public PresentationQueue(VulkanContext context, int queueIndex) {
            super(context, getPresentationQueueFamilyIndex(context), queueIndex);
        }

        private static int getPresentationQueueFamilyIndex(VulkanContext context) {
            int i = 0;
            try(MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer ib = stack.mallocInt(1);

                for(VkQueueFamilyProperties properties : context.getPhysicalDevice().getVkQueueFamilyProperties()) {
                    vkGetPhysicalDeviceSurfaceSupportKHR(
                            context.getPhysicalDevice().getVkPhysicalDevice(),
                            i,
                            context.getSurface().getVkSurface(),
                            ib
                    );

                    if(ib.get(0) == VK_TRUE) {
                        return i;
                    }
                }
            }

            throw new RuntimeException("Failed to get presentation queue family index");
        }
    }

    VkQueue getVkQueue() {
        return vkQueue;
    }
}
