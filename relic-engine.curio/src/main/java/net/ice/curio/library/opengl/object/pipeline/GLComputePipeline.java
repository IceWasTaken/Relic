package net.ice.curio.library.opengl.object.pipeline;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.pipeline.ComputePipeline;
import org.tinylog.Logger;

import java.util.List;

import static org.lwjgl.opengl.GL11.GL_TRUE;
import static org.lwjgl.opengl.GL20.*;

public class GLComputePipeline extends ComputePipeline {

	private final int shaderProgram;

	public GLComputePipeline(GraphicsContext context, String programName) {
		super(context);

		this.shaderProgram = loadProgram(programName);
	}

	@Override
	public void bindPipeline() {
		glUseProgram(shaderProgram);
	}

	private int loadProgram(String path) {
		int program = glCreateProgram();

		List<GLShader> shaders = GLShader.loadProgram(context, path);
		for(GLShader shader : shaders) {
			if(shader.getShaderHandle() == 0) {
				Logger.error("[Pipeline] Invalid shader passed to pipeline");
			}

			glAttachShader(program, shader.getShaderHandle());
		}

		glLinkProgram(program);
		glValidateProgram(program);

		if(glGetProgrami(program, GL_VALIDATE_STATUS) != GL_TRUE) {
			String log = glGetProgramInfoLog(program);

			throw new RuntimeException(log);
		}

		shaders.forEach(shader -> glDetachShader(program, shader.getShaderHandle()));
		shaders.forEach(shader -> glDeleteShader(shader.getShaderHandle()));

		return program;
	}
}
