package net.iskyla.relic.core.rendering;

import net.iskyla.curio.graphics.StorageLayout;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.pipeline.state.BlendingState;
import net.iskyla.curio.graphics.object.pipeline.state.DepthState;
import net.iskyla.curio.graphics.pass.RenderPass;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.object.pipeline.*;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.curio.graphics.object.resource.Texture;
import net.iskyla.curio.library.stb.Bitmap;
import net.iskyla.heirloom.io.resource.Resource;
import net.iskyla.relic.core.particle.ParticleSystem;
import org.joml.Matrix4f;

public final class ParticleRenderer extends RenderPass<Renderer> {

	private Texture sprite;
	//private VertexArrayObject vertexArray;
	private Buffer vertexBuffer;

	float[] particle_quad = {
			-0.5f, -0.5f, 0.0f,
			0.5f, -0.5f, 0.0f,
			-0.5f,  0.5f, 0.0f,
			0.5f,  0.5f, 0.0f,
	};

	public ParticleRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {
		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.programName("particle_render")
						.renderPassAttachments(renderer.lightRenderer.getLightAttachments())
						.primitiveType(Pipeline.PrimitiveType.TRIANGLE_STRIP)
						.depthState(
								new DepthState()
										.depthWrite(false)
										.depthTest(true)
						)
						.blendingState(
								new BlendingState()
										.blend(true)
										.blendingEquation(BlendingState.BlendingEquation.ADD)
										.blendingFactor(BlendingState.BlendingFactor.ONE, BlendingState.BlendingFactor.ONE_MINUS_SOURCE_ALPHA)
						)
						.storageLayouts(new StorageLayout[]{})

		);

//		uniforms.createUniform("viewMatrix");
//		uniforms.createUniform("projectionMatrix");
//		uniforms.createUniform("cameraRight");
//		uniforms.createUniform("cameraUp");
//		uniforms.createUniform("billboardSize");
//		uniforms.createUniform("sprite");
//		uniforms.createUniform("index");

		//this.vertexArray = new VertexArrayObject(context);
//		this.vertexBuffer = Buffer.BufferAllocator.createBuffer(context).writable().allocate(particle_quad.length * 4L);
//
//		vertexArray.bind();
//
//		vertexBuffer.putFloat(0, particle_quad);
//
//		vertexArray.vertexBuffer(0, vertexBuffer, 0, 12);
//		vertexArray.floatAttribute(0, 3, false, 0);
//		vertexArray.attributeBinding(0, 0);
//		vertexArray.enableAttribute(0);
//
//		vertexArray.unbind();

		this.sprite = context.createTexture(new Bitmap(Resource.getResource("relic", "assets/textures/smoke1.png")));

		//this.vertexBuffer.unmap();
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		ParticleSystem particleSystem = ParticleSystem.getInstance();
		pipeline.bindPipeline(false);

		for (int i = 0; i < particleSystem.getParticleCount(); i++) {
			Matrix4f viewMatrix = renderer.application.getCurrentScene().getCamera().getViewMatrix();

//			uniforms.setUniform("projectionMatrix", renderer.application.getCurrentScene().getMatrix().getProjMatrix());
//			uniforms.setUniform("viewMatrix", renderer.application.getCurrentScene().getCamera().getViewMatrix());
//			uniforms.setUniform("cameraRight", new Vector3f(viewMatrix.get(0, 0), viewMatrix.get(1, 0), viewMatrix.get(2, 0)));
//			uniforms.setUniform("cameraUp", new Vector3f(viewMatrix.get(0, 1), viewMatrix.get(1, 1), viewMatrix.get(2, 1)));
//
//			uniforms.setUniform("index", i);
//			uniforms.setUniform("billboardSize", new Vector2f(1, 1));
//			uniforms.setUniform("sprite", 0);

			///context.attachTexture(sprite, 0);

			///vertexArray.bind();
			//commandBuffer.drawArrays(this, 0, 4);
			//vertexArray.unbind();
		}
	}
}
