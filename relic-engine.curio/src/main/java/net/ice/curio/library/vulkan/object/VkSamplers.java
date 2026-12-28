package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

import java.nio.LongBuffer;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;

public class VkSamplers extends Samplers {

	public VkSamplers(GraphicsContext context) {
		super(context);
	}

	@Override
	protected Sampler createSampler(GraphicsContext context, SamplerFormat format) {
		return new VkSampler((VulkanContext) context, format);
	}

	public static class VkSampler extends Samplers.Sampler {
		private final long handle;

		public VkSampler(VulkanContext context, SamplerFormat format) {
			super(context);

			try(MemoryStack stack = MemoryStack.stackPush()) {
				VkSamplerCreateInfo createInfo = VkSamplerCreateInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_SAMPLER_CREATE_INFO)
						.magFilter(getSamplerOption(format.magFilter))
						.minFilter(getSamplerOption(format.minFilter))

						.unnormalizedCoordinates(false)
						.compareEnable(false)
						.compareOp(VK_COMPARE_OP_NEVER)
						.minLod(0.0f)
						//.maxLod(1.0f)
						.mipLodBias(0.0f)

						.anisotropyEnable(true)
						.maxAnisotropy(16.0f);

				LongBuffer handleBuff = stack.mallocLong(1);
				checkVulkan(context.getDevice().createSampler(createInfo, handleBuff), "Failed to create sampler");
				handle = handleBuff.get(0);
			}
		}

		@Override
		public long getHandle() {
			return handle;
		}

		private int getSamplerOption(SamplerOption option) {
			return switch(option) {
				case REPEAT -> VK_SAMPLER_ADDRESS_MODE_REPEAT;
				case LINEAR -> VK_FILTER_LINEAR;
				case NEAREST -> VK_FILTER_NEAREST;
				case CLAMP_TO_EDGE -> VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE;
				case LINEAR_MIPMAP_LINEAR -> VK_SAMPLER_MIPMAP_MODE_LINEAR;
				case NEAREST_MIPMAP_LINEAR -> VK_SAMPLER_MIPMAP_MODE_NEAREST;
			};
		}
	}
}
