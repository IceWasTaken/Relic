package net.ice.curio.graphics;

import net.ice.curio.graphics.object.Attachment;
import net.ice.heirloom.math.Extent2D;
import net.ice.heirloom.math.Offset2D;

public class RenderingInfo {

	public int flags = 0;
	public Offset2D offset; //VkOffset2D
	public Extent2D extent; //VkExtent2D
	public int layerCount;
	public int viewMask;
	public int colorAttachmentCount;
	public RenderPassAttachments attachments;
	public Attachment attachment;
	public boolean clear;

	public RenderingInfo() {}

	public RenderingInfo flags(int flags) {
		this.flags = flags;
		return this;
	}

	public RenderingInfo offset(Offset2D offset) {
		this.offset = offset;
		return this;
	}

	public RenderingInfo extent(Extent2D extent) {
		this.extent = extent;
		return this;
	}

	public RenderingInfo layerCount(int layerCount) {
		this.layerCount = layerCount;
		return this;
	}

	public RenderingInfo viewMask(int viewMask) {
		this.viewMask = viewMask;
		return this;
	}

	public RenderingInfo colorAttachmentCount(int colorAttachmentCount) {
		this.colorAttachmentCount = colorAttachmentCount;
		return this;
	}

	public RenderingInfo attachments(RenderPassAttachments attachments) {
		this.attachments = attachments;
		this.clear = true;
		return this;
	}

	public RenderingInfo attachment(Attachment attachment) {
		this.attachment = attachment;
		this.clear = true;
		return this;
	}

	public RenderingInfo disableClear() {
		this.clear = false;
		return this;
	}

}
