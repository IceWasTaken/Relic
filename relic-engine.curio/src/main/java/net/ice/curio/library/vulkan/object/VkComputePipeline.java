package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.pipeline.ComputePipeline;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.VkComputePipelineCreateInfo;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineShaderStageCreateInfo;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.List;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK10.VK_SHADER_STAGE_COMPUTE_BIT;

public class VkComputePipeline extends ComputePipeline {

	private static final ByteBuffer SHADER_ENTRY_POINT = MemoryUtil.memUTF8("main");

	private final long vkPipeline;
	private final long vkPipelineLayout;

	public VkComputePipeline(VulkanContext context, String programName, StorageLayout[] layouts, int pushConstantSize) {
		super(context);
		Logger.debug("Creating compute pipeline");

		try (var stack = MemoryStack.stackPush()) {
			LongBuffer lp = stack.callocLong(1);
			ByteBuffer main = stack.UTF8("main");

//			VkPushConstantRange.Buffer vpcr = null;
//			if (buildInfo.pushConstantsSize() > 0) {
//				vpcr = VkPushConstantRange.calloc(1, stack)
//						.stageFlags(VK_SHADER_STAGE_COMPUTE_BIT)
//						.offset(0)
//						.size(buildInfo.pushConstantsSize());
//			}

			DescriptorSetLayout[] descSetLayouts = createLayout(layouts);
			int numLayouts = descSetLayouts.length;
			LongBuffer ppLayout = stack.mallocLong(numLayouts);
			for (int i = 0; i < numLayouts; i++) {
				ppLayout.put(i, descSetLayouts[i].getVkDescriptorSetLayout());
			}
			VkPipelineLayoutCreateInfo pPipelineLayoutCreateInfo = VkPipelineLayoutCreateInfo.calloc(stack)
					.sType$Default()
					.pSetLayouts(ppLayout)
					.pPushConstantRanges(null);

			checkVulkan(context.getDevice().createPipelineLayout(pPipelineLayoutCreateInfo, lp), "Failed to create pipeline layout");
			vkPipelineLayout = lp.get(0);

			VkComputePipelineCreateInfo.Buffer computePipelineCreateInfo = VkComputePipelineCreateInfo.calloc(1, stack)
					.sType$Default()
					.stage(createShaderStage(context, stack, programName))
					.layout(vkPipelineLayout);

			checkVulkan(context.getDevice().createComputePipeline(context.getPipelineCache().getVkPipelineCache(), computePipelineCreateInfo, lp), "Error creating compute pipeline");
			vkPipeline = lp.get(0);
		}
	}

	@Override
	public void bindPipeline() {

	}

	private VkPipelineShaderStageCreateInfo createShaderStage(VulkanContext context, MemoryStack stack, String programName) {
		List<VkShader> shader = VkShader.loadProgram(context, programName);

		VkPipelineShaderStageCreateInfo stage = VkPipelineShaderStageCreateInfo.calloc(stack);

		stage.sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
				.stage(getStage(shader.getFirst().getType()))
				.module(shader.getFirst().getHandle())
				.pName(SHADER_ENTRY_POINT);

		return stage;
	}

	private int getStage(Shader.Type shaderType) {
		return switch (shaderType) {
			case VERTEX -> VK_SHADER_STAGE_VERTEX_BIT;
			case FRAGMENT -> VK_SHADER_STAGE_FRAGMENT_BIT;
			case GEOMETRY -> VK_SHADER_STAGE_GEOMETRY_BIT;
			case COMPUTE -> VK_SHADER_STAGE_COMPUTE_BIT;
			case SPV -> 0;
		};
	}

	private DescriptorSetLayout[] createLayout(StorageLayout[] storageLayouts) {
		DescriptorSetLayout[] result = new DescriptorSetLayout[storageLayouts.length];
		for(int i = 0; i < storageLayouts.length; i++) {
			result[i] = (DescriptorSetLayout) storageLayouts[i];
		}

		return result;
	}
}
