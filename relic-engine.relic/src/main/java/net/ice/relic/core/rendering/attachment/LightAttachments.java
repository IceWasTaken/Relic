package net.ice.relic.core.rendering.attachment;

import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;

public final class LightAttachments extends RenderPassAttachments {

	private final Attachment lightAttachment;
	//private final Attachment depthAttachment;

	public LightAttachments(GraphicsContext context) {
		super(context);

		this.lightAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		//this.depthAttachment = createDepthAttachment(1, new RGBColor(0, 0, 0, 255));
	}

	@Override
	public Texture.Format getColorFormat() {
		return Texture.Format.RGBA32F;
	}

	@Override
	public Texture.Format getDepthFormat() {
		return null;
	}
}
