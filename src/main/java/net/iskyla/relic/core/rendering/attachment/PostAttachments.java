package net.iskyla.relic.core.rendering.attachment;

import net.iskyla.curio.graphics.RenderPassAttachments;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.object.Attachment;
import net.iskyla.curio.graphics.object.resource.Texture;
import net.iskyla.heirloom.color.RGBColor;

public final class PostAttachments extends RenderPassAttachments {

	private final Attachment colorAttachment;
	//private final Attachment depthAttachment;

	public PostAttachments(GraphicsContext context) {
		super(context);

		this.colorAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		//this.depthAttachment = createDepthAttachment(1, new RGBColor(0, 0, 0, 255));
	}

	@Override
	public Texture.Format getColorFormat() {
		return Texture.Format.RGBA16F;
	}

	@Override
	public Texture.Format getDepthFormat() {
		return null;
	}
}
