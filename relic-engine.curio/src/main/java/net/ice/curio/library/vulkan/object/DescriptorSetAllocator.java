package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageAllocator;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.structure.DescriptorPoolSize;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDebugUtilsObjectNameInfoEXT;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.VK10.VK_OBJECT_TYPE_DESCRIPTOR_SET;

public class DescriptorSetAllocator extends StorageAllocator {

	private final Map<String, DescriptorSetInfo> descriptorSets;
	private final List<DescriptorPoolInfo> descriptorPools;
	private final Map<StorageLayout.Type, Integer> availableCounts;

	private final VulkanContext context;

	public DescriptorSetAllocator(VulkanContext context) {
		Logger.debug("Creating descriptor allocator");
		this.context = context;
		this.descriptorSets = new HashMap<>();
		this.descriptorPools = new ArrayList<>();
		this.availableCounts = new HashMap<>();

		availableCounts.put(StorageLayout.Type.UNIFORM_BUFFER, context.getPhysicalDevice().getPhysicalDeviceProperties().getLimits().maxDescriptorSetUniformBuffers());
		availableCounts.put(StorageLayout.Type.COMBINED_SAMPLER_BOUND, context.getPhysicalDevice().getPhysicalDeviceProperties().getLimits().maxDescriptorSetSamplers());
		availableCounts.put(StorageLayout.Type.COMBINED_SAMPLER, context.getPhysicalDevice().getPhysicalDeviceProperties().getLimits().maxDescriptorSetSamplers());
		availableCounts.put(StorageLayout.Type.STORAGE_BUFFER, context.getPhysicalDevice().getPhysicalDeviceProperties().getLimits().maxDescriptorSetStorageBuffers());
	}

	@Override
	public Storage[] create(String name, int count, StorageLayout storageLayout) {
		DescriptorPoolInfo target = null;
		int offset = 0;

		for(DescriptorPoolInfo poolInfo : descriptorPools) {
			target = poolInfo;
			for(StorageLayout.Layout layout : storageLayout.getLayouts()) {
				StorageLayout.Type descType = layout.type();
				Integer available = poolInfo.count.get(descType);
				if(available == null) {
					throw new RuntimeException("Unknown desc set type: " + descType);
				}
				Integer max = availableCounts.get(descType);
				if(count > max) {
					throw new RuntimeException("Cannot create more than " + max + " for descriptor type " + descType);
				}
				if(available < count) {
					target = null;
					break;
				}
			}
			if(target != null) {
				break;
			}
			offset++;
		}

		if(target == null) {
			target = createDescPoolInfo(availableCounts);
			descriptorPools.add(target);
			offset++;
		}

		DescriptorSet[] result = new DescriptorSet[count];
		for(int i = 0; i < count; i++) {
			DescriptorSet descSet = new DescriptorSet(context, target.pool, (DescriptorSetLayout) storageLayout);
			result[i] = descSet;
		}
		descriptorSets.put(name, new DescriptorSetInfo(result, offset));

		//update descriptors
		for (StorageLayout.Layout layoutInfo : storageLayout.getLayouts()) {
			StorageLayout.Type descType = layoutInfo.type();
			target.count.put(descType, target.count.get(descType) - count);
		}

		int i = 0;
		for(DescriptorSet set : result) {
			try(MemoryStack stack = MemoryStack.stackPush()) {
				VkDebugUtilsObjectNameInfoEXT objName = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
						.objectType(VK_OBJECT_TYPE_DESCRIPTOR_SET)
						.objectHandle(set.vkDescriptorSet)
						.pObjectName(stack.UTF8(name + "_" + i));

				context.getDevice().setObjectName(objName);
			}
		}


		return result;
	}

	private DescriptorPoolInfo createDescPoolInfo(Map<StorageLayout.Type, Integer> descLimits) {
		Map<StorageLayout.Type, Integer> descCount = new HashMap<>();
		List<DescriptorPoolSize> descTypeCounts = new ArrayList<>();
		descLimits.forEach((k, v) -> {
			descCount.put(k, v);
			descTypeCounts.add(new DescriptorPoolSize().type(k).count(v));
		});
		DescriptorPool descPool = new DescriptorPool(context, descTypeCounts);
		return new DescriptorPoolInfo(descCount, descPool);
	}

	@Override
	public Storage get(String id) {
		return descriptorSets.get(id).sets[0];
	}

	@Override
	public Storage get(String id, int index) {
		return descriptorSets.get(id).sets[index];
	}

	record DescriptorSetInfo(DescriptorSet[] sets, int poolOffset){}
	record DescriptorPoolInfo(Map<StorageLayout.Type, Integer> count, DescriptorPool pool){}
}
