package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.RenderPassInput;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Buffer;
import org.jetbrains.annotations.Range;
import org.lwjgl.vulkan.VkPipelineVertexInputStateCreateInfo;
import org.lwjgl.vulkan.VkVertexInputAttributeDescription;
import org.lwjgl.vulkan.VkVertexInputBindingDescription;

import static org.lwjgl.vulkan.VK10.*;

public class VkRenderPassInput extends RenderPassInput {

	private final VkPipelineVertexInputStateCreateInfo vertexInputCreateInfo;
	private final VkVertexInputAttributeDescription.Buffer vertexAttributes;
	private final VkVertexInputBindingDescription.Buffer vertexBindings;

	public VkRenderPassInput(GraphicsContext context, VertexInput vertexInput) {
		super(context, vertexInput);

		this.vertexAttributes = VkVertexInputAttributeDescription.calloc(vertexInput.attributeCount());

		int i = 0;
		int stride = 0;
		for(VertexInput.AttributeFormat attributeFormat : vertexInput.formats()) {
			vertexAttributes.get(i)
					.binding(0)
					.location(i)
					.format(getInputType(attributeFormat.type()))
					.offset(stride);

			i++;
			stride += getSize(attributeFormat.type());
		}

		this.vertexBindings = VkVertexInputBindingDescription.calloc(1)
				.binding(0)
				.stride(stride)
				.inputRate(VK_VERTEX_INPUT_RATE_VERTEX);

		this.vertexInputCreateInfo = VkPipelineVertexInputStateCreateInfo.calloc()
				.sType(VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO)
				.pVertexBindingDescriptions(vertexBindings)
				.pVertexAttributeDescriptions(vertexAttributes);
	}

	@Override
	public void bind(
			CommandBuffer commandBuffer,
			Buffer[] vertexBuffers,
			Buffer indexBuffer,
			boolean useShort
	) {
		commandBuffer.bindVertexBuffer(0, vertexBuffers);
		commandBuffer.bindIndexBuffer(indexBuffer, useShort);
	}

	public VkPipelineVertexInputStateCreateInfo getVertexInputCreateInfo() {
		return vertexInputCreateInfo;
	}

	private int getInputType(InputType type) {
		return switch(type) {
			case RGBA -> VK_FORMAT_R8G8B8A8_UNORM;
			case RGB -> VK_FORMAT_R8G8B8_UNORM;
			case RG -> VK_FORMAT_R8G8_UNORM;
			case R -> VK_FORMAT_R8_UNORM;
			case VEC4 -> VK_FORMAT_R32G32B32A32_SFLOAT;
			case VEC3 -> VK_FORMAT_R32G32B32_SFLOAT;
			case VEC2 -> VK_FORMAT_R32G32_SFLOAT;
		};
	}

	private int getSize(InputType type) {
		return switch(type) {
			case RGBA -> 4;
			case RGB -> 3;
			case RG -> 2;
			case R -> 1;
			case VEC4 -> 16;
			case VEC3 -> 12;
			case VEC2 -> 8;
		};
	}
}
