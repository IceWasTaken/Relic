package net.ice.curio.library.vulkan.object.structure;

import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDescriptorPoolSize;

import static org.lwjgl.vulkan.VK10.*;

public class DescriptorPoolSize implements VulkanStruct<VkDescriptorPoolSize> {

	private int type;
	private int descriptorCounts;

	@Override
	public VkDescriptorPoolSize createStruct(MemoryStack stack) {
		return VkDescriptorPoolSize.calloc(stack)
				.type(type)
				.descriptorCount(descriptorCounts);
	}

	public DescriptorPoolSize type(StorageLayout.Type type) {
		this.type = switch(type) {
			case COMBINED_SAMPLER_BOUND, COMBINED_SAMPLER -> VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER;
			case UNIFORM_BUFFER -> VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
			case STORAGE_BUFFER -> VK_DESCRIPTOR_TYPE_STORAGE_BUFFER;
		};
		return this;
	}

	public DescriptorPoolSize type(int type) {
		this.type = type;
		return this;
	}

	public DescriptorPoolSize count(int count) {
		this.descriptorCounts = count;
		return this;
	}

	public int type() {
		return type;
	}

	public int descriptorCounts() {
		return descriptorCounts;
	}
}
