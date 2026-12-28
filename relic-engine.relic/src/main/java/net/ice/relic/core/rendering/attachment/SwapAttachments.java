package net.ice.relic.core.rendering.attachment;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.object.Attachment;
import net.ice.heirloom.color.RGBColor;

public class SwapAttachments extends RenderPassAttachments {

	private final Attachment[] attachments;

	public SwapAttachments(GraphicsContext context) {
		super(context);

		this.attachments = createSwapChainAttachments(new RGBColor(0, 0, 0, 0));
	}

	public Attachment[] getSwapChainAttachments() {
		return attachments;
	}
}
