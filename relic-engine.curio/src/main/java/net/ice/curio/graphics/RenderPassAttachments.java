package net.ice.curio.graphics;

import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;

import java.util.ArrayList;
import java.util.List;

public abstract class RenderPassAttachments {

	private int width;
	private int height;
	private int highestLayerCount = 1;

	private Attachment depthAttachment;

	private final List<Attachment> attachments;
	private final GraphicsContext context;

	public RenderPassAttachments(GraphicsContext context) {
		this(context, context.swapChain.getSize().width(), context.swapChain.getSize().height());
	}

	public RenderPassAttachments(GraphicsContext context, int width, int height) {
		this.context = context;

		this.width = width;
		this.height = height;

		attachments = new ArrayList<>();
	}

	protected Attachment createColorAttachment(int layers, RGBColor clearColor) {
		this.highestLayerCount = Math.max(highestLayerCount, layers);

		Attachment att = context.createColorAttachment(width, height, layers, getColorFormat(), clearColor);
		attachments.add(att);
		return att;
	}

	protected Attachment[] createSwapChainAttachments(RGBColor clearColor) {
		return context.createSwapChainAttachments(getColorFormat(), clearColor);
	}

	protected Attachment createDepthAttachment(int layers, RGBColor clearColor) {
		this.highestLayerCount = Math.max(highestLayerCount, layers);

		Attachment att = context.createDepthAttachment(width, height, layers, getDepthFormat(), clearColor);
		this.depthAttachment = att;
		return att;
	}

	public void resize(int newWidth, int newHeight) {
		List<Attachment> copyOfAttachments = new ArrayList<>(attachments);
		this.width = newWidth;
		this.height = newHeight;

		attachments.clear();
		for (Attachment attachment : copyOfAttachments) {
			attachments.add(attachment.recreate(newWidth, newHeight));
		}

		if(depthAttachment != null) {
			depthAttachment = depthAttachment.recreate(newWidth, newHeight);
		}
	}

	//default impl in case there's no depth/color attachments
	public Texture.Format getColorFormat(){return null;}
	public Texture.Format getDepthFormat(){return null;}

	public List<Attachment> getAttachments() {
		return attachments;
	}

	public Attachment getDepthAttachment() {
		return depthAttachment;
	}

	public int getHighestLayerCount() {
		return highestLayerCount;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
}
