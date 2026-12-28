package net.ice.curio.library.vulkan.object;

import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.structure.DescriptorPoolSize;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.tinylog.Logger;

import java.nio.LongBuffer;
import java.util.List;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;

public class DescriptorPool {

	private final long vkDescriptorPool;

	private List<DescriptorPoolSize> descriptorTypeCounts;

	public DescriptorPool(VulkanContext context, List<DescriptorPoolSize> descriptorTypeCounts) {
		Logger.info("Creating descriptor pool");

		this.descriptorTypeCounts = descriptorTypeCounts;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			int maxSets = 0;

			VkDescriptorPoolSize.Buffer typeCounts = VkDescriptorPoolSize.calloc(descriptorTypeCounts.size(), stack);
			int i = 0;
			for(DescriptorPoolSize descriptorTypeCount : descriptorTypeCounts){
				maxSets += descriptorTypeCount.descriptorCounts();

				typeCounts.get(i)
						.type(descriptorTypeCount.type())
						.descriptorCount(descriptorTypeCount.descriptorCounts());

				i++;
			}

			VkDescriptorPoolCreateInfo descriptorPoolCreateInfo = VkDescriptorPoolCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO)
					.flags(VK_DESCRIPTOR_POOL_CREATE_FREE_DESCRIPTOR_SET_BIT)
					.pPoolSizes(typeCounts)
					.maxSets(maxSets);

			LongBuffer handleBuffer = stack.mallocLong(1);
			checkVulkan(context.getDevice().createDescriptorPool(descriptorPoolCreateInfo, handleBuffer), "Failed to create descriptor pool]");

			this.vkDescriptorPool = handleBuffer.get(0);
		}
	}

	public long getVkDescriptorPool() {
		return vkDescriptorPool;
	}
}
