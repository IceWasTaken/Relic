package net.ice.curio.library.opengl.object.pipeline;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.pipeline.Shader;
import org.tinylog.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.lwjgl.opengl.ARBComputeShader.GL_COMPUTE_SHADER;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL32.GL_GEOMETRY_SHADER;

public class GLShader extends Shader {

	private final int shaderHandle;

	private GLShader(GraphicsContext context, String path, Type type) {
		super(context, type);

		this.shaderHandle = glCreateShader(getTypeEnum());

		glShaderSource(shaderHandle, loadFile(path));
		glCompileShader(shaderHandle);

		if(glGetShaderi(shaderHandle, GL_COMPILE_STATUS) != GL_TRUE) {
			Logger.error(glGetShaderInfoLog(shaderHandle));

			throw new RuntimeException("Shader failed to compile");
		}
	}

	public static List<GLShader> loadProgram(GraphicsContext context, String programPath) {
		Path dir = Paths.get("resources/relic/data/rendering/gl/shaders/" + programPath + "/");
		List<GLShader> shaderList = new ArrayList<>();
		try(Stream<Path> stream = Files.list(dir)) {
			stream.forEach((path -> {
				Type type = getShaderTypeFromFileExtension(path.toFile().getName());
				shaderList.add(new GLShader(
						context,
						programPath + "/" + path.toFile().getName(),
						type
				));
			}));
		} catch(IOException e) {
			Logger.error("[GLShader]: Failed to read shader program");
		}
		return shaderList;
	}

	@Override
	protected String getDirectoryPrefix() {
		return "gl";
	}

	private int getTypeEnum() {
		return switch(type) {
			case VERTEX -> GL_VERTEX_SHADER;
			case FRAGMENT -> GL_FRAGMENT_SHADER;
			case GEOMETRY -> GL_GEOMETRY_SHADER;
			case COMPUTE -> GL_COMPUTE_SHADER;
			case SPV -> 0;
		};
	}

	public int getShaderHandle() {
		return shaderHandle;
	}
}
