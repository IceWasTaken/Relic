package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.library.opengl.object.texture.GLTexture;
import org.lwjgl.system.MemoryStack;

import java.nio.IntBuffer;

import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0;
import static org.lwjgl.opengl.GL30.GL_DEPTH_ATTACHMENT;
import static org.lwjgl.opengl.GL30C.*;
import static org.lwjgl.opengl.GL32C.GL_FRAMEBUFFER_INCOMPLETE_LAYER_TARGETS;
import static org.lwjgl.opengl.KHRDebug.glObjectLabel;

public class GLFramebuffer {

	private final int handle;
	private final GraphicsContext context;
	private final RenderPassAttachments renderPassAttachments;

	private final int width;
	private final int height;

	public GLFramebuffer(GraphicsContext context, RenderPassAttachments attachments) {
		this.handle = glCreateFramebuffers();


		this.context = context;
		this.renderPassAttachments = attachments;

		this.width = attachments.getWidth();
		this.height = attachments.getHeight();

		try(MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer drawBuffers = stack.mallocInt(attachments.getAttachments().size());

			int i = 0;
			for(Attachment attachment : attachments.getAttachments()) {
				GLTexture texture = (GLTexture) attachment.getTexture();

				glNamedFramebufferTexture(handle, GL_COLOR_ATTACHMENT0 + i, texture.getTextureID(), 0);
				drawBuffers.put(i, GL_COLOR_ATTACHMENT0 + i);
				i++;
			}

			if(attachments.getDepthAttachment() != null) {
				glNamedFramebufferTexture(handle, GL_DEPTH_ATTACHMENT, attachments.getDepthAttachment().getTexture().getID(), 0);
			}
			glNamedFramebufferDrawBuffers(handle, drawBuffers);
		}

		assertComplete();
	}

	public void bind() {
		glBindFramebuffer(GL_FRAMEBUFFER, handle);
	}

	public void bind(int target) {
		glBindFramebuffer(target, handle);
	}

	public void setObjLabel(String label) {
		glObjectLabel(GL_FRAMEBUFFER, handle, "framebuffer_" + label);
	}

	public void clear() {
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
	}

	public void cleanup() {
		glDeleteFramebuffers(handle);
	}

	public void assertComplete() {
		int status = glCheckNamedFramebufferStatus(handle, GL_FRAMEBUFFER);
		switch (status) {
			case GL_FRAMEBUFFER_UNDEFINED -> throw new RuntimeException("Specified framebuffer is the default read or draw framebuffer, but the default framebuffer does not exist.");
			case GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT -> throw new RuntimeException("Framebuffer attachment points are framebuffer incomplete. (Width/Height of textures may be 0!)");
			case GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT  -> throw new RuntimeException("Framebuffer does not have at least one image attached to it.");
			case GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER  -> throw new RuntimeException("Value of GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE is GL_NONE for any color attachment point(s) named by GL_DRAW_BUFFERi.");
			case GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER  -> throw new RuntimeException("GL_READ_BUFFER is not GL_NONE and the value of GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE is GL_NONE for the color attachment point named by GL_READ_BUFFER");
			case GL_FRAMEBUFFER_UNSUPPORTED  -> throw new RuntimeException("Combination of internal formats of the attached images violates an implementation-dependent set of restrictions.");
			case GL_FRAMEBUFFER_INCOMPLETE_MULTISAMPLE  -> throw new RuntimeException("Value of GL_RENDERBUFFER_SAMPLES is not the same for all attached renderbuffers; if the value of GL_TEXTURE_SAMPLES is the not same for all attached textures; or, if the attached images are a mix of renderbuffers and textures, the value of GL_RENDERBUFFER_SAMPLES does not match the value of GL_TEXTURE_SAMPLES.");
			case GL_FRAMEBUFFER_INCOMPLETE_LAYER_TARGETS  -> throw new RuntimeException("Framebuffer attachment is layered, and any populated attachment is not layered, or if all populated color attachments are not from textures of the same target.");
			case GL_FRAMEBUFFER_COMPLETE -> {}
			default -> throw new RuntimeException("[GLFramebuffer]: Unknown framebuffer status: " + status);
		}
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
}
