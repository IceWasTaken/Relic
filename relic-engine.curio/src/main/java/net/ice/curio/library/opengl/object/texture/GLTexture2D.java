package net.ice.curio.library.opengl.object.texture;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.library.stb.Bitmap;
import org.tinylog.Logger;

import static org.lwjgl.opengl.ARBBindlessTexture.*;
import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11C.GL_TEXTURE_2D;

public final class GLTexture2D extends GLTexture {

	private final int textureID;
	private long textureHandle;

	//normal texture
	private GLTexture2D(
			GraphicsContext context,
			Bitmap bitmap,
			Format format,
			boolean useMipmaps
	) {
		super(context, bitmap);

		this.textureID = glCreateTextures(GL_TEXTURE_2D);
		int width = bitmap.getWidth();
		int height = bitmap.getHeight();
		int levels = 1;

		if(useMipmaps) {
			levels = (int) Math.floor(log2(Math.max(width, height))) + 1;
		}

		glTextureStorage2D(textureID, levels, getInternalFormat(format), width, height);
		glTextureSubImage2D(textureID, 0, 0, 0, width, height, getBaseFormat(format), GL_UNSIGNED_BYTE, bitmap.getData());

		if(useMipmaps) {
			glGenerateTextureMipmap(textureID);
		}

		bitmap.cleanup();

		generateBindless(context.samplers.SAMPLER_TRILINEAR_FILTERING);
	}

	//empty texture
	private GLTexture2D(
			GraphicsContext context,
			Format format,
			int width,
			int height,
			boolean useMipmaps
	) {
		super(context, new Bitmap(width, height, 4, null));

		this.textureID = glCreateTextures(GL_TEXTURE_2D);

		int levels = 1;

		if(useMipmaps) {
			levels = (int) Math.floor(log2(Math.max(width, height))) + 1;
		}

		glTextureStorage2D(textureID, levels, getInternalFormat(format), width, height);
	}

	public static GLTexture2D createTexture(GraphicsContext context, Format format, Bitmap bitmap) {
		return new GLTexture2D(context, bitmap, format, false);
	}

	public static GLTexture2D createTextureWithMipmaps(GraphicsContext context, Format format, Bitmap bitmap) {
		return new GLTexture2D(context, bitmap, format, true);
	}

	public static GLTexture2D createEmptyTexture(GraphicsContext context, Format format, int width, int height) {
		return new GLTexture2D(context, format, width, height, false);
	}

	public static GLTexture2D createEmptyTextureWithMipmaps(GraphicsContext context, Format format, int width, int height) {
		return new GLTexture2D(context, format, width, height, true);
	}

	public GLTexture2D generateBindless(Samplers.Sampler sampler) {
		generateBindlessHandle(sampler);
		return this;
	}

	public void generateBindlessHandle(Samplers.Sampler sampler) {
		//renderdoc does not support bindless textures...
		if(!context.usingRenderDoc()) {
			this.textureHandle = glGetTextureSamplerHandleARB(textureID, (int) sampler.getHandle());
			if (textureHandle == 0L) {
				Logger.error("[GLTexture2D]: Failed to get bindless handle for texture.");
				return;
			}

			glMakeTextureHandleResidentARB(textureHandle);

			if(!glIsTextureHandleResidentARB(textureHandle)) {
				Logger.error("[GLTexture2D]: Texture handle not resident: {}");
			}

			int error;
			if((error = glGetError()) != GL_NO_ERROR) {
				throw new RuntimeException("[GLTexture2D]: Encountered error while creating texture: " + error);
			}
		} else {
			//...so just return 0 to prevent it from crashing
			textureHandle = 0;
		}
	}

	@Override
	public int getTextureID() {
		return textureID;
	}

	@Override
	public void init(CommandBuffer commandBuffer) {

	}

	@Override
	public void cleanupBuffer() {

	}

	@Override
	public long getHandle() {
		return textureHandle;
	}
}
