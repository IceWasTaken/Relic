package net.ice.relic.core.rendering.attachment;

import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;

public final class SceneAttachments extends RenderPassAttachments {

	private final Attachment positionAttachment;
	private final Attachment albedoAttachment;
	private final Attachment normalAttachment;
	private final Attachment pbrAttachment;

	private final Attachment depthAttachment;

	public SceneAttachments(GraphicsContext context) {
		super(context);

		this.positionAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		this.albedoAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		this.normalAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		this.pbrAttachment = createColorAttachment(1, new RGBColor(0, 0, 0, 255));
		this.depthAttachment = createDepthAttachment(1, new RGBColor(0, 0, 0, 255));
	}

	@Override
	public Texture.Format getColorFormat() {
		return Texture.Format.RGBA16F;
	}

	@Override
	public Texture.Format getDepthFormat() {
		return Texture.Format.D32F;
	}
}
