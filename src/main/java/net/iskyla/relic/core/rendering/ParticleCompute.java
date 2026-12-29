package net.iskyla.relic.core.rendering;

import net.iskyla.curio.graphics.StorageLayout;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.pipeline.Shader;
import net.iskyla.curio.graphics.pass.ComputePass;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.relic.core.particle.ParticleSystem;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ParticleCompute extends ComputePass<Renderer> {

	public ParticleCompute(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer, CommandBuffer commandBuffer) {
		StorageLayout.Layout layout = new StorageLayout.Layout(StorageLayout.Type.STORAGE_BUFFER, 0, 1, Shader.SHADER_STAGE_COMPUTE);

		StorageLayout storageLayout = context.createStorageLayout(layout);

		this.pipeline = context.createComputePipeline(
				"particle_compute",
				storageLayout,
				0
		);
	}

	@Override
	public void compute(Renderer renderer, CommandBuffer commandBuffer) {
		//AbstractUniforms uniforms = pipeline.getUniforms();

		pipeline.bindPipeline();

		Matrix4f projMatrix = renderer.getCurrentScene().getMatrix().getProjMatrix();
		Matrix4f viewMatrix = renderer.getCurrentScene().getCamera().getViewMatrix();

		int size = (ParticleSystem.getInstance().getParticleCount() + 64 - 1) / 64;

//		uniforms.setUniform("viewProjectionMatrix", projMatrix.mul(viewMatrix, new Matrix4f()));
//		uniforms.setUniform("particleCount", ParticleSystem.getInstance().getParticleCount());
//		uniforms.setUniform("deltaTime", renderer.application.getClock().getDeltaTime());
//		uniforms.setUniform("nearPlane", ProjectionMatrix.Z_NEAR);
//		uniforms.setUniform("farPlane", ProjectionMatrix.Z_FAR);

		//context.attachTexture(renderer.sceneRenderer.getSceneAttachments().getDepthAttachment().getTexture(), 0);
		//context.attachTexture(renderer.sceneRenderer.getSceneAttachments().getAttachments().get(3).getTexture(), 1);

//		uniforms.setUniform("sceneDepth", 0);
//		uniforms.setUniform("sceneNormal", 1);

		//commandBuffer.compute(size, 1, 1);
	}

	public record Particle(
			Vector4f color,
			Vector3f position,
			Vector3f velocity,
			Vector2f scale,
			float life,
			float collisionSize
	){}
}
