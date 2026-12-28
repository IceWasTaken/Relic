package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBindingFlagsCreateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;

import java.nio.IntBuffer;
import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK12.VK_DESCRIPTOR_BINDING_PARTIALLY_BOUND_BIT;
import static org.lwjgl.vulkan.VK12.VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_BINDING_FLAGS_CREATE_INFO;

public class DescriptorSetLayout extends StorageLayout {

	protected long vkDescriptorSetLayout;

	public DescriptorSetLayout(VulkanContext context, Layout[] layouts) {
		super(layouts);
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkDescriptorSetLayoutBinding.Buffer layoutBindings = VkDescriptorSetLayoutBinding.calloc(layouts.length, stack);
			int i = 0;
			for (Layout layout : layouts) {
				layoutBindings.get(i)
						.descriptorType(getLayoutType(layout.type()))
						.binding(layout.binding())
						.descriptorCount(layout.count())
						.stageFlags(layout.stage());

				i++;
			}

			IntBuffer flags = stack.mallocInt(1);
			flags.put(VK_DESCRIPTOR_BINDING_PARTIALLY_BOUND_BIT);

			VkDescriptorSetLayoutBindingFlagsCreateInfo flagsCreateInfo = VkDescriptorSetLayoutBindingFlagsCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_BINDING_FLAGS_CREATE_INFO)
					.bindingCount(layouts.length)
					.pBindingFlags(flags);

			VkDescriptorSetLayoutCreateInfo vkLayoutInfo = VkDescriptorSetLayoutCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_CREATE_INFO)
					.pNext(flagsCreateInfo)
					.pBindings(layoutBindings);

			LongBuffer handleBuffer = stack.mallocLong(1);
			checkVulkan(context.getDevice().createDescriptorSetLayout(vkLayoutInfo, handleBuffer), "Failed to create descriptor set layout");
			this.vkDescriptorSetLayout = handleBuffer.get(0);
		}
	}

	public long getVkDescriptorSetLayout() {
		return vkDescriptorSetLayout;
	}

	private int getLayoutType(StorageLayout.Type type) {
		return switch(type) {
			case COMBINED_SAMPLER_BOUND, COMBINED_SAMPLER -> VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER;
			case UNIFORM_BUFFER -> VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
			case STORAGE_BUFFER -> VK_DESCRIPTOR_TYPE_STORAGE_BUFFER;
		};
	}
}
