package net.ice.curio.library.opengl.object.texture;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.stb.Bitmap;

import static org.lwjgl.opengl.ARBBindlessTexture.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12C.GL_BGRA;
import static org.lwjgl.opengl.GL30C.GL_DEPTH_COMPONENT32F;
import static org.lwjgl.opengl.GL30C.GL_RG;
import static org.lwjgl.opengl.GL30C.GL_RG32F;
import static org.lwjgl.opengl.GL30C.GL_RG8;
import static org.lwjgl.opengl.GL30C.GL_RGBA16F;
import static org.lwjgl.opengl.GL30C.GL_RGBA32F;
import static org.lwjgl.opengl.GL41C.GL_RGB565;

public abstract class GLTexture extends Texture {

    public abstract int getTextureID();

    public GLTexture(GraphicsContext context, Bitmap image) {
        super(context, image);

        while(glGetError() != GL_NO_ERROR);
    }

    public void cleanup() {
        if (getHandle() != 0L) {
            glMakeTextureHandleNonResidentARB(getHandle());
        }
        glDeleteTextures(getTextureID());
    }

    @Override
    public int getID() {
        return getTextureID();
    }

    public static int getInternalFormat(Format format) {
        return switch(format) {
            case RGBA32F -> GL_RGBA32F;
            case RGBA16F -> GL_RGBA16F;
            case RGBA8 -> GL_RGBA8;

			case RGB565 -> GL_RGB565;
	        case RGB5_A1 -> GL_RGB5_A1;
	        case RGB -> GL_RGB8;

            case RG32F -> GL_RG32F;
            case RG -> GL_RG8;
			case BGRA8 -> GL_RGBA8;
	        case D32F -> GL_DEPTH_COMPONENT32F;
        };
    }

    public static int getBaseFormat(Format format) {
        return switch(format) {
            case RGBA32F, RGBA16F, RGBA8, RGB5_A1 -> GL_RGBA;
			case RGB565, RGB -> GL_RGB;
			case RG32F, RG -> GL_RG;
            case BGRA8 -> GL_BGRA;
	        case D32F -> GL_DEPTH_COMPONENT32F;
        };
    }
}
