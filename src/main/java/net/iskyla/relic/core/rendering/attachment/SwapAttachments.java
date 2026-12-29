package net.iskyla.relic.core.rendering.attachment;

import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.RenderPassAttachments;
import net.iskyla.curio.graphics.object.Attachment;
import net.iskyla.heirloom.color.RGBColor;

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
