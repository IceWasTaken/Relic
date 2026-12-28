package net.ice.curio.library.vulkan.object.structure;

import net.ice.curio.graphics.RenderingInfo;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.library.vulkan.object.VkAttachment;
import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import net.ice.heirloom.math.Rect2D;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.toVkRect;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK13.*;

public class VulkanRenderingInfo extends RenderingInfo implements VulkanStruct<VkRenderingInfo> {

	VkRenderingInfo renderingInfo;

	public VulkanRenderingInfo(MemoryStack stack, RenderingInfo renderingInfo) {
		this.flags = renderingInfo.flags;
		this.offset = renderingInfo.offset;
		this.extent = renderingInfo.extent;
		this.layerCount = renderingInfo.layerCount;
		this.viewMask = renderingInfo.viewMask;
		this.colorAttachmentCount = renderingInfo.colorAttachmentCount;
		this.attachments = renderingInfo.attachments;
		this.attachment = renderingInfo.attachment;

		this.renderingInfo = createStruct(stack);
	}

	@Override
	public VkRenderingInfo createStruct(MemoryStack stack) {
		VkRenderingAttachmentInfo.Buffer info;
		if(attachments != null) {
			info = VkRenderingAttachmentInfo.calloc(
					attachments.getAttachments().size()
			).sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO);
			int i = 0;
			for (Attachment attachment : attachments.getAttachments()) {
				VkAttachment vkAttachment = (VkAttachment) attachment;
				VulkanTexture texture = (VulkanTexture) attachment.getTexture();
				Vector4f color = vkAttachment.getClearColor().div().vec4f();
				int loadOp = clear ? VK_ATTACHMENT_LOAD_OP_CLEAR : VK_ATTACHMENT_LOAD_OP_LOAD;
				info.put(
						i,
						texture.getImageView().createAttachmentInfo(
								VK_IMAGE_LAYOUT_ATTACHMENT_OPTIMAL,
								loadOp,
								VK_ATTACHMENT_STORE_OP_STORE,
								VkClearValue.calloc(stack)
										.color(
												VkClearColorValue.calloc(stack)
														.float32(0, color.x)
														.float32(1, color.y)
														.float32(2, color.z)
														.float32(3, color.w)
										)
						)
				);
				i++;
			}
		} else {
			if(this.attachment == null) {
				throw new IllegalStateException();
			}

			VulkanTexture texture = (VulkanTexture) attachment.getTexture();
			Vector4f color = attachment.getClearColor().div().vec4f();
			int loadOp = clear ? VK_ATTACHMENT_LOAD_OP_CLEAR : VK_ATTACHMENT_LOAD_OP_LOAD;
			info = VkRenderingAttachmentInfo.calloc(1)
					.sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO)
					.put(
							0,
							texture.getImageView().createAttachmentInfo(
									VK_IMAGE_LAYOUT_ATTACHMENT_OPTIMAL,
									loadOp,
									VK_ATTACHMENT_STORE_OP_STORE,
									VkClearValue.calloc(stack)
											.color(
													VkClearColorValue.calloc(stack)
															.float32(0, color.x)
															.float32(1, color.y)
															.float32(2, color.z)
															.float32(3, color.w)
											)
							)
					);
		}

		return VkRenderingInfo.calloc()
				.sType(VK_STRUCTURE_TYPE_RENDERING_INFO)
				.flags(flags)
				.renderArea(toVkRect(new Rect2D(extent, offset), stack))
				.layerCount(layerCount)
				.viewMask(viewMask)
				.pColorAttachments(
					info
				);
	}

	public VkRenderingInfo getRenderingInfo() {
		return renderingInfo;
	}
}
