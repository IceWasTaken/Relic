package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import net.ice.curio.library.vulkan.utils.VulkanUtils;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.LongBuffer;
import java.util.Collection;
import java.util.List;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;

public class DescriptorSet extends Storage {

	protected long vkDescriptorSet;

	private final VulkanContext context;

	public DescriptorSet(VulkanContext context, DescriptorPool pool, DescriptorSetLayout storageLayout) {
		super(context, storageLayout);
		this.context = context;
		try(MemoryStack stack = MemoryStack.stackPush()) {
			LongBuffer setLayout = stack.mallocLong(1).put(storageLayout.vkDescriptorSetLayout).flip();


			VkDescriptorSetAllocateInfo allocateInfo = VkDescriptorSetAllocateInfo.calloc(stack)
					.sType$Default()
					.descriptorPool(pool.getVkDescriptorPool())
					.pSetLayouts(setLayout);

			LongBuffer handleBuffer = stack.mallocLong(1);
			checkVulkan(context.getDevice().allocateDescriptorSets(allocateInfo, handleBuffer), "Failed to create descriptor set");

			this.vkDescriptorSet = handleBuffer.get(0);
		}
	}

	@Override
	public void setBuffer(Buffer buffer, long size, StorageLayout.Layout layout) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkDescriptorBufferInfo.Buffer bufferInfo = VkDescriptorBufferInfo.calloc(1, stack)
					.buffer(buffer.getHandle())
					.offset(0)
					.range(size);

			VkWriteDescriptorSet.Buffer descriptorSet = VkWriteDescriptorSet.calloc(1, stack);


			descriptorSet.get(0)
					.sType$Default()
					.dstSet(vkDescriptorSet)
					.dstBinding(layout.binding())
					.descriptorType(VulkanUtils.getType(layout.type()))
					.descriptorCount(1)
					.pBufferInfo(bufferInfo);

			context.getDevice().updateDescriptorSets(descriptorSet);
		}
	}

	@Override
	public void setImageAttachments(List<Texture> images, Samplers.Sampler sampler, int binding) {
		Logger.info("Updating image attachments");
		try(MemoryStack stack = MemoryStack.stackPush()) {
			int count = images.size();

			int i = 0;
			VkWriteDescriptorSet.Buffer descriptorSet = VkWriteDescriptorSet.calloc(count, stack);

			for(Texture texture : images) {
				VulkanTexture vkTexture = (VulkanTexture) texture;

				VkDescriptorImageInfo.Buffer imageInfo = VkDescriptorImageInfo.calloc(1, stack)
						.imageView(texture.getHandle())
						.sampler(sampler.getHandle());

				imageInfo.imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);
				if(vkTexture.getImageView().isDepthImage()) {
					imageInfo.imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL);
				}

				descriptorSet.get(i)
						.sType$Default()
						.dstSet(vkDescriptorSet)
						.dstBinding(binding + i)
						.descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
						.descriptorCount(1)
						.pImageInfo(imageInfo);

				i++;
			}

			context.getDevice().updateDescriptorSets(descriptorSet);
		}
	}

	@Override
	public void setImageAttachment(Texture image, Samplers.Sampler sampler, int binding) {
		Logger.info("Updating image attachments");
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkWriteDescriptorSet.Buffer descriptorSet = VkWriteDescriptorSet.calloc(1, stack);

			VkDescriptorImageInfo.Buffer imageInfo = VkDescriptorImageInfo.calloc(1, stack)
					.imageView(image.getHandle())
					.sampler(sampler.getHandle());

			imageInfo.imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);

			descriptorSet.get(0)
					.sType$Default()
					.dstSet(vkDescriptorSet)
					.dstBinding(binding)
					.descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
					.descriptorCount(1)
					.pImageInfo(imageInfo);

			context.getDevice().updateDescriptorSets(descriptorSet);
		}
	}

	@Override
	public void setImageAttachment(long image, Samplers.Sampler sampler, int binding) {
		Logger.info("Updating image attachments");
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkWriteDescriptorSet.Buffer descriptorSet = VkWriteDescriptorSet.calloc(1, stack);

			VkDescriptorImageInfo.Buffer imageInfo = VkDescriptorImageInfo.calloc(1, stack)
					.imageView(image)
					.sampler(sampler.getHandle());

			imageInfo.imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);

			descriptorSet.get(0)
					.sType$Default()
					.dstSet(vkDescriptorSet)
					.dstBinding(binding)
					.descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
					.descriptorCount(1)
					.pImageInfo(imageInfo);

			context.getDevice().updateDescriptorSets(descriptorSet);
		}
	}

	@Override
	public void setImages(List<Texture> images, Samplers.Sampler sampler, int binding) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			int count = images.size();

			VkDescriptorImageInfo.Buffer imageInfos = VkDescriptorImageInfo.calloc(count, stack);

			int i = 0;
			for(Texture texture : images) {
				VulkanTexture vkTexture = (VulkanTexture) texture;

				VkDescriptorImageInfo imageInfo = imageInfos.get(i)
						.imageView(texture.getHandle())
						.sampler(sampler.getHandle());

				imageInfo.imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);
				if(vkTexture.getImageView().isDepthImage()) {
					imageInfo.imageLayout(VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL);
				}

				i++;
			}

			VkWriteDescriptorSet.Buffer descriptorSet = VkWriteDescriptorSet.calloc(1, stack);
			descriptorSet.get(0)
					.sType$Default()
					.dstSet(vkDescriptorSet)
					.dstBinding(binding)
					.dstArrayElement(0)
					.descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER)
					.descriptorCount(count)
					.pImageInfo(imageInfos);

			context.getDevice().updateDescriptorSets(descriptorSet);
		}
	}

	@Override
	public long getHandle() {
		return vkDescriptorSet;
	}
}
