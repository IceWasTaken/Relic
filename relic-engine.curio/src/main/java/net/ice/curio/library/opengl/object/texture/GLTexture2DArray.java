package net.ice.curio.library.opengl.object.texture;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.library.stb.Bitmap;
import org.tinylog.Logger;

import static org.lwjgl.opengl.ARBBindlessTexture.*;
import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.ARBDirectStateAccess.glGenerateTextureMipmap;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30C.GL_TEXTURE_2D_ARRAY;

public class GLTexture2DArray extends GLTexture {

	private final int textureID;
	private long textureHandle;

	private GLTexture2DArray(
			GraphicsContext context,
			Bitmap bitmap,
			Format format,
			int layers,
			boolean useMipmaps
	) {
		super(context, bitmap);

		this.textureID = glCreateTextures(GL_TEXTURE_2D_ARRAY);
		int width = bitmap.getWidth();
		int height = bitmap.getHeight();
		int levels = 1;

		if(useMipmaps) {
			levels = (int) Math.floor(log2(Math.max(width, height))) + 1;
		}

		glTextureStorage3D(textureID, levels, getInternalFormat(format), width, height, layers);
		for (int i = 0; i < layers; i++) {
			glTextureSubImage3D(textureID, levels, 0, 0, 0, width, height, i, getBaseFormat(format), GL_UNSIGNED_BYTE, bitmap.getData());
		}

		if(useMipmaps) {
			glGenerateTextureMipmap(textureID);
		}

		bitmap.cleanup();
	}

	private GLTexture2DArray(
			GraphicsContext context,
			Format format,
			int width,
			int height,
			int layers,
			boolean useMipmaps
	) {
		super(context, new Bitmap(width, height, 4, null));

		this.textureID = glCreateTextures(GL_TEXTURE_2D_ARRAY);

		int levels = 1;

		if(useMipmaps) {
			levels = (int) Math.floor(log2(Math.max(width, height))) + 1;
		}


		glTextureStorage3D(textureID, levels, getInternalFormat(format), width, height, layers);
	}

	public static GLTexture2DArray createTexture(GraphicsContext context, Format format, Bitmap bitmap, int layers) {
		return new GLTexture2DArray(context, bitmap, format, layers, false);
	}

	public static GLTexture2DArray createTextureWithMipmaps(GraphicsContext context, Format format, Bitmap bitmap, int layers) {
		return new GLTexture2DArray(context, bitmap, format, layers, true);
	}

	public static GLTexture2DArray createEmptyTexture(GraphicsContext context, Format format, int width, int height, int layers) {
		return new GLTexture2DArray(context, format, width, height, layers, false);
	}

	public static GLTexture2DArray createEmptyTextureWithMipmaps(GraphicsContext context, Format format, int width, int height, int layers) {
		return new GLTexture2DArray(context, format, width, height, layers, true);
	}

	public GLTexture2DArray generateBindless(Samplers.Sampler sampler) {
		generateBindlessHandle(sampler);
		return this;
	}

	public void generateBindlessHandle(Samplers.Sampler sampler) {
		//renderdoc does not support bindless textures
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
			//so just return 0 to prevent it from crashing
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

