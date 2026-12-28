package net.ice.curio.library.opengl.util;

import net.ice.curio.library.opengl.exception.OpenGLException;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

import java.util.function.Supplier;

import static org.lwjgl.opengl.ARBFramebufferNoAttachments.*;
import static org.lwjgl.opengl.ARBFramebufferNoAttachments.GL_MAX_FRAMEBUFFER_LAYERS;
import static org.lwjgl.opengl.ARBShaderStorageBufferObject.*;
import static org.lwjgl.opengl.ARBShaderStorageBufferObject.GL_MAX_SHADER_STORAGE_BLOCK_SIZE;
import static org.lwjgl.opengl.GL11.glGetError;
import static org.lwjgl.opengl.GL11.glGetIntegerv;
import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL12C.GL_MAX_3D_TEXTURE_SIZE;
import static org.lwjgl.opengl.GL13C.GL_MAX_CUBE_MAP_TEXTURE_SIZE;
import static org.lwjgl.opengl.GL14C.GL_MAX_TEXTURE_LOD_BIAS;
import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.GL_MAX_ARRAY_TEXTURE_LAYERS;
import static org.lwjgl.opengl.GL30C.GL_MAX_COLOR_ATTACHMENTS;
import static org.lwjgl.opengl.GL30C.GL_MAX_RENDERBUFFER_SIZE;
import static org.lwjgl.opengl.GL31C.*;
import static org.lwjgl.opengl.GL32C.GL_MAX_FRAGMENT_INPUT_COMPONENTS;
import static org.lwjgl.opengl.GL32C.GL_MAX_VERTEX_OUTPUT_COMPONENTS;
import static org.lwjgl.opengl.GL40C.GL_MAX_GEOMETRY_SHADER_INVOCATIONS;
import static org.lwjgl.opengl.GL40C.GL_MAX_TESS_GEN_LEVEL;
import static org.lwjgl.opengl.GL41C.GL_MAX_FRAGMENT_UNIFORM_VECTORS;
import static org.lwjgl.opengl.GL41C.GL_MAX_VERTEX_UNIFORM_VECTORS;
import static org.lwjgl.opengl.GL42.GL_MAX_IMAGE_UNITS;

public class GLUtil {

	public static void checkGL(Runnable call, String message) {
		while(glGetError() != 0){}

		try {
			call.run();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

		int err = glGetError();
		if(err != 0) {
			throw switch(err) {
				case GL_INVALID_VALUE -> new OpenGLException(format(message, "GL_INVALID_VALUE"));
				default -> new IllegalStateException(format(message, String.valueOf(err)));
			};
		}
	}

	public static <T> T checkGL(Supplier<T> call, String message) {
		while(glGetError() != 0){}

		T buffer;
		try {
			buffer = call.get();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

		int err = glGetError();
		if(err != 0) {
			throw switch(err) {
				case GL_INVALID_VALUE -> new OpenGLException(format(message, "GL_INVALID_VALUE"));
				default -> new OpenGLException(format(message, String.valueOf(err)));
			};
		}

		return buffer;
	}

	public static void logGLInfo() {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			System.out.print("\n");
			Logger.info("------------ OpenGL INFO ------------");
			Logger.info("OpenGL Version: " + glGetString(GL_VERSION));
			Logger.info("OpenGL Renderer: " + glGetString(GL_RENDERER));
			Logger.info("OpenGL Vendor: " + glGetString(GL_VENDOR));
			Logger.info("OpenGL Shading Language Version: " + glGetString(GL_SHADING_LANGUAGE_VERSION));
			Logger.info("-------------------------------------\n");
			Logger.info("-------- OpenGL Texture Max Values --------");
			Logger.info("GL_MAX_TEXTURE_SIZE: " + getIntegerValue(GL_MAX_TEXTURE_SIZE));
			Logger.info("GL_MAX_3D_TEXTURE_SIZE: " + getIntegerValue(GL_MAX_3D_TEXTURE_SIZE));
			Logger.info("GL_MAX_CUBE_MAP_TEXTURE_SIZE: " + getIntegerValue(GL_MAX_CUBE_MAP_TEXTURE_SIZE));
			Logger.info("GL_MAX_ARRAY_TEXTURE_LAYERS: " + getIntegerValue(GL_MAX_ARRAY_TEXTURE_LAYERS));
			Logger.info("GL_MAX_TEXTURE_BUFFER_SIZE: " + getIntegerValue(GL_MAX_TEXTURE_BUFFER_SIZE));
			Logger.info("GL_MAX_TEXTURE_IMAGE_UNITS: " + getIntegerValue(GL_MAX_TEXTURE_IMAGE_UNITS));
			Logger.info("GL_MAX_VERTEX_TEXTURE_IMAGE_UNITS: " + getIntegerValue(GL_MAX_VERTEX_TEXTURE_IMAGE_UNITS));
			Logger.info("GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS: " + getIntegerValue(GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS));
			Logger.info("GL_MAX_TEXTURE_LOD_BIAS: " + getIntegerValue(GL_MAX_TEXTURE_LOD_BIAS));
			Logger.info("GL_MAX_TESS_GEN_LEVEL: " + getIntegerValue(GL_MAX_TESS_GEN_LEVEL));
			Logger.info("GL_MAX_IMAGE_UNITS: " + getIntegerValue(GL_MAX_IMAGE_UNITS));
			Logger.info("-------------------------------------\n");
			Logger.info("-------- OpenGL Shader Max Values --------");
			Logger.info("GL_MAX_VERTEX_ATTRIBS: " + getIntegerValue(GL_MAX_VERTEX_ATTRIBS));
			Logger.info("GL_MAX_VERTEX_UNIFORM_COMPONENTS: " + getIntegerValue(GL_MAX_VERTEX_UNIFORM_COMPONENTS));
			Logger.info("GL_MAX_VERTEX_UNIFORM_VECTORS: " + getIntegerValue(GL_MAX_VERTEX_UNIFORM_VECTORS));
			Logger.info("GL_MAX_VERTEX_OUTPUT_COMPONENTS: " + getIntegerValue(GL_MAX_VERTEX_OUTPUT_COMPONENTS));
			Logger.info("GL_MAX_FRAGMENT_UNIFORM_COMPONENTS: " + getIntegerValue(GL_MAX_FRAGMENT_UNIFORM_COMPONENTS));
			Logger.info("GL_MAX_FRAGMENT_UNIFORM_VECTORS: " + getIntegerValue(GL_MAX_FRAGMENT_UNIFORM_VECTORS));
			Logger.info("GL_MAX_FRAGMENT_INPUT_COMPONENTS: " + getIntegerValue(GL_MAX_FRAGMENT_INPUT_COMPONENTS));
			Logger.info("GL_MAX_GEOMETRY_SHADER_INVOCATIONS: " + getIntegerValue(GL_MAX_GEOMETRY_SHADER_INVOCATIONS));
			Logger.info("GL_MAX_COMBINED_VERTEX_UNIFORM_COMPONENTS: " + getIntegerValue(GL_MAX_COMBINED_VERTEX_UNIFORM_COMPONENTS));
			Logger.info("GL_MAX_COMBINED_FRAGMENT_UNIFORM_COMPONENTS: " + getIntegerValue(GL_MAX_COMBINED_FRAGMENT_UNIFORM_COMPONENTS));
			Logger.info("GL_MAX_COMPUTE_SHADER_STORAGE_BLOCKS: " + getIntegerValue(GL_MAX_COMPUTE_SHADER_STORAGE_BLOCKS));
			Logger.info("GL_MAX_VERTEX_SHADER_STORAGE_BLOCKS: " + getIntegerValue(GL_MAX_VERTEX_SHADER_STORAGE_BLOCKS));
			Logger.info("GL_MAX_FRAGMENT_SHADER_STORAGE_BLOCKS: " + getIntegerValue(GL_MAX_FRAGMENT_SHADER_STORAGE_BLOCKS));
			Logger.info("GL_MAX_SHADER_STORAGE_BLOCK_SIZE: " + getIntegerValue(GL_MAX_SHADER_STORAGE_BLOCK_SIZE));
			Logger.info("-------------------------------------\n");
			Logger.info("-------- Framebuffer Limits --------");
			Logger.info("GL_MAX_COLOR_ATTACHMENTS: " + getIntegerValue(GL_MAX_COLOR_ATTACHMENTS));
			Logger.info("GL_MAX_FRAMEBUFFER_WIDTH: " + getIntegerValue(GL_MAX_FRAMEBUFFER_WIDTH));
			Logger.info("GL_MAX_FRAMEBUFFER_HEIGHT: " + getIntegerValue(GL_MAX_FRAMEBUFFER_HEIGHT));
			Logger.info("GL_MAX_FRAMEBUFFER_SAMPLES: " + getIntegerValue(GL_MAX_FRAMEBUFFER_SAMPLES));
			Logger.info("GL_MAX_FRAMEBUFFER_LAYERS: " + getIntegerValue(GL_MAX_FRAMEBUFFER_LAYERS));
			Logger.info("GL_MAX_RENDERBUFFER_SIZE: " + getIntegerValue(GL_MAX_RENDERBUFFER_SIZE));
			Logger.info("-------------------------------------\n");
			Logger.info("-------- Shader Storage Info --------");
			Logger.info("GL_MAX_SHADER_STORAGE_BLOCK_SIZE: " + getIntegerValue(GL_MAX_SHADER_STORAGE_BLOCK_SIZE));
			Logger.info("-------------------------------------\n");
		} catch (Exception e) {
			Logger.error("Error retrieving OpenGL information", e);
		}
	}

	private static int getIntegerValue(int parameter) {
		int[] value = new int[1];
		glGetIntegerv(parameter, value);
		return value[0];
	}

	private static String format(String message, String message2) {
		return message + " - " + message2;
	}

}
