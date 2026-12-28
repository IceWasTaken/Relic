package net.ice.curio.library.opengl.object.pipeline;

import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.Viewport;
import net.ice.curio.graphics.object.pipeline.state.BlendingState;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.library.opengl.object.GLFramebuffer;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.library.opengl.object.GLViewport;
import org.joml.Vector4f;
import org.tinylog.Logger;

import java.util.List;

import static org.lwjgl.opengl.EXTDepthBoundsTest.GL_DEPTH_BOUNDS_TEST_EXT;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.glBindFramebuffer;
import static org.lwjgl.opengl.GL32.GL_DEPTH_CLAMP;

public class GLPipeline extends Pipeline {

	private final int shaderProgram;
	private final int primitiveType;

	private final RasterizationState.Struct rasterizationState;
	private final DepthState.Struct depthState;
	private final BlendingState.Struct blendingState;

	private final RenderPassAttachments renderPassAttachments;
	private final Viewport viewport;
	private final Vector4f clearColor;
	private final String programName;

	private GLFramebuffer framebuffer;
	private StorageLayout[] storageLayouts;

	public GLPipeline(GraphicsContext context, PipelineBuilder pipeline) {
		super(context, pipeline);

		Logger.debug("Creating new graphics pipeline");

		this.shaderProgram = loadProgram(pipeline.programName());
		this.programName = pipeline.programName();
		this.renderPassAttachments = pipeline.renderPassAttachments();
		this.storageLayouts = pipeline.storageLayouts();

		this.viewport = new GLViewport(context.getWindow().getFramebufferSize(), pipeline.reverseZ());
		this.primitiveType = getModeFromPrimitiveType(pipeline.primitiveType());

		this.rasterizationState = new RasterizationState.Struct(
				getPolygonMode(pipeline.rasterizationState()),
				getFrontFace(pipeline.rasterizationState()),
				getCullMode(pipeline.rasterizationState()),
				pipeline.rasterizationState().clampDepth(),
				pipeline.rasterizationState().lineWidth()
		);

		if(pipeline.renderPassAttachments() != null && pipeline.renderPassAttachments().getDepthAttachment() != null) {
			this.depthState = new DepthState.Struct(
					pipeline.depthState().depthTest(),
					pipeline.depthState().depthWrite(),
					pipeline.depthState().depthBoundTest(),
					pipeline.depthState().stencilTest(),
					getCompareFunction(pipeline.depthState().compareFunction())
			);
		} else {
			this.depthState = new DepthState.Struct(
					false,
					false,
					false,
					false,
					GL_ALWAYS
			);
		}

		this.blendingState = new BlendingState.Struct(
				pipeline.blendingState().blend(),
				getBlendingEquation(pipeline.blendingState().colorBlendingEquation()),
				getBlendingEquation(pipeline.blendingState().alphaBlendingEquation()),
				getBlendingFactor(pipeline.blendingState().sourceColorBlendingFactor()),
				getBlendingFactor(pipeline.blendingState().destinationColorBlendingFactor()),
				getBlendingFactor(pipeline.blendingState().sourceAlphaBlendingFactor()),
				getBlendingFactor(pipeline.blendingState().destinationAlphaBlendingFactor())
		);

		if(pipeline.renderPassAttachments() != null && pipeline.drawTo() == null) {
			this.framebuffer = new GLFramebuffer(context, pipeline.renderPassAttachments());
			this.framebuffer.setObjLabel(pipeline.programName());
			this.clearColor = pipeline.renderPassAttachments().getAttachments().getFirst().getClearColor().div().vec4f();
		} else {
			this.clearColor = new Vector4f();
		}

		if(pipeline.renderPassAttachments() == null && pipeline.drawTo() != null) {
			GLPipeline glPipeline = (GLPipeline) pipeline.drawTo().getPipeline();

			this.framebuffer = glPipeline.framebuffer;
		}


	}

	@Override
	public void bindPipeline(boolean clear) {
		glUseProgram(shaderProgram);
		viewport.bind();

		glClearColor(clearColor.x, clearColor.y, clearColor.z, clearColor.w);

		//VkPipelineRasterizationStateCreateInfo
		glPolygonMode(GL_FRONT_AND_BACK, rasterizationState.polygonMode());
		if(rasterizationState.cullMode() == GL_NONE) {
			glDisable(GL_CULL_FACE);
		} else {
			glCullFace(rasterizationState.cullMode());
		}
		glFrontFace(rasterizationState.frontFace());
		glEnableDisable(rasterizationState.clampDepth(), GL_DEPTH_CLAMP);
		glLineWidth(rasterizationState.lineWidth());

		//VkPipelineDepthStencilStateCreateInfo
		glEnableDisable(depthState.depthTest(), GL_DEPTH_TEST);
		glDepthMask(depthState.depthWrite());
		glDepthFunc(depthState.compareFunction());
		glEnableDisable(depthState.depthBoundTest(), GL_DEPTH_BOUNDS_TEST_EXT);
		glEnableDisable(depthState.stencilTest(), GL_STENCIL_TEST);

		//VkPipelineColorBlendAttachmentState
		glEnableDisable(blendingState.enableBlending(), GL_BLEND);
		glBlendEquationSeparate(blendingState.colorBlendingEquation(), blendingState.alphaBlendingEquation());
		glBlendFuncSeparate(
				blendingState.sourceColorBlendingFactor(),
				blendingState.destinationColorBlendingFactor(),
				blendingState.sourceAlphaBlendingFactor(),
				blendingState.destinationAlphaBlendingFactor()
		);


		if(framebuffer != null) {
			framebuffer.bind();
		} else {
			glBindFramebuffer(GL_FRAMEBUFFER, 0);
		}

		if(clear) {
			glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
		}
	}

	@Override
	public void updateScissor() {
		if(framebuffer != null) {
			glScissor(0, 0, framebuffer.getWidth(), framebuffer.getHeight());
		} else {
			glScissor(0, 0, context.getWindow().getFramebufferSize().width(), context.getWindow().getFramebufferSize().height());
		}
	}

	@Override
	public void updateViewport() {
		if(framebuffer  != null) {
			glViewport(0, 0, framebuffer.getWidth(), framebuffer.getHeight());
		} else {
			glViewport(0, 0, context.getWindow().getFramebufferSize().width(), context.getWindow().getFramebufferSize().height());
		}
	}

	public void resize(int width, int height) {
		if(framebuffer != null && renderPassAttachments != null) {
			GLFramebuffer fb = framebuffer;
			fb.cleanup();

			renderPassAttachments.resize(width, height);

			framebuffer = new GLFramebuffer(context, renderPassAttachments);
			this.framebuffer.setObjLabel(programName);
		}
		viewport.resize(width, height);
	}

	public GLFramebuffer getFramebuffer() {
		return framebuffer;
	}

	private void glEnableDisable(boolean enable, int val) {
		if(enable) {
			glEnable(val);
		} else {
			glDisable(val);
		}
	}

	private int getModeFromPrimitiveType(PrimitiveType primitiveType) {
		return switch(primitiveType) {
			case POINT -> GL_POINTS;
			case LINE -> GL_LINES;
			case LINE_LOOP -> GL_LINE_LOOP;
			case LINE_STRIP -> GL_LINE_STRIP;
			case TRIANGLE -> GL_TRIANGLES;
			case TRIANGLE_STRIP -> GL_TRIANGLE_STRIP;
			case TRIANGLE_FAN -> GL_TRIANGLE_FAN;
		};
	}

	private int getPolygonMode(RasterizationState rasterizationState) {
		return switch(rasterizationState.polygonMode()) {
			case FILL -> GL_FILL;
			case LINE -> GL_LINE;
			case POINT -> GL_POINT;
		};
	}

	private int getCullMode(RasterizationState rasterizationState) {
		return switch(rasterizationState.cullMode()) {
			case NONE -> GL_NONE;
			case FRONT -> GL_FRONT;
			case BACK -> GL_BACK;
			case FRONT_AND_BACK -> GL_FRONT_AND_BACK;
		};
	}

	private int getFrontFace(RasterizationState rasterizationState) {
		return switch(rasterizationState.frontFace()) {
			case CLOCKWISE -> GL_CW;
			case COUNTER_CLOCKWISE -> GL_CCW;
		};
	}

	private int getCompareFunction(DepthState.CompareFunction compareFunction) {
		return switch(compareFunction) {
			case NEVER -> GL_NEVER;
			case LESS -> GL_LESS;
			case EQUAL -> GL_EQUAL;
			case LESS_OR_EQUAL -> GL_LEQUAL;
			case GREATER -> GL_GREATER;
			case NOT_EQUAL -> GL_NOTEQUAL;
			case GREATER_OR_EQUAL -> GL_GEQUAL;
			case ALWAYS -> GL_ALWAYS;
		};
	}

	private int getBlendingEquation(BlendingState.BlendingEquation equation) {
		return switch(equation) {
			case ADD -> GL_FUNC_ADD;
			case SUBTRACT -> GL_FUNC_SUBTRACT;
			case REVERSE_SUBTRACT -> GL_FUNC_REVERSE_SUBTRACT;
			case MIN -> GL_MIN;
			case MAX -> GL_MAX;
		};
	}

	private int getBlendingFactor(BlendingState.BlendingFactor blendingFactor) {
		return switch(blendingFactor) {
			case ZERO -> GL_ZERO;
			case ONE -> GL_ONE;
			case SOURCE_COLOR -> GL_SRC_COLOR;
			case ONE_MINUS_SOURCE_COLOR -> GL_ONE_MINUS_SRC_COLOR;
			case DESTINATION_COLOR -> GL_DST_COLOR;
			case ONE_MINUS_DESTINATION_COLOR -> GL_ONE_MINUS_DST_COLOR;
			case SOURCE_ALPHA -> GL_SRC_ALPHA;
			case ONE_MINUS_SOURCE_ALPHA -> GL_ONE_MINUS_SRC_ALPHA;
			case DESTINATION_ALPHA -> GL_DST_ALPHA;
			case ONE_MINUS_DESTINATION_ALPHA -> GL_ONE_MINUS_DST_ALPHA;
			case CONSTANT_COLOR -> GL_CONSTANT_COLOR;
			case ONE_MINUS_CONSTANT_COLOR -> GL_ONE_MINUS_CONSTANT_COLOR;
			case CONSTANT_ALPHA -> GL_CONSTANT_ALPHA;
			case ONE_MINUS_CONSTANT_ALPHA -> GL_ONE_MINUS_CONSTANT_ALPHA;
		};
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

	@Override
	public int getPrimitiveType() {
		return primitiveType;
	}

	public StorageLayout[] getStorageLayouts() {
		return storageLayouts;
	}
}
