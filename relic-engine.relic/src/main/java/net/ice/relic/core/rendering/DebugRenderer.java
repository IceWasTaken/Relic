package net.ice.relic.core.rendering;

import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.pipeline.*;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.heirloom.color.RGBColor;
import net.ice.relic.core.scene.Scene;
import net.ice.relic.core.scene.light.Light;
import net.ice.relic.core.scene.primitives.threed.LineCube;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DebugRenderer extends RenderPass<Renderer> {

	//private VertexArrayObject vertexArrayObject;

	private Buffer vertexBuffer;
	private Buffer indexBuffer;

	private static RGBColor notVisibleColor = new RGBColor(78, 59, 255);
	private static RGBColor visibleColor = notVisibleColor.lighter();

	private final LineCube lineCube = new LineCube();

	public DebugRenderer(GraphicsContext context) {
		super(context);
	}

	@Override
	public void init(Renderer renderer) {

		this.pipeline = context.createPipeline(
				new Pipeline.PipelineBuilder(context)
						.renderPassAttachments(renderer.postRenderer.getPostAttachments())
						.programName("debug")
						.primitiveType(Pipeline.PrimitiveType.LINE)
						.depthState(
								new DepthState()
										.depthTest(false)
										.depthWrite(false)
						)
						.storageLayouts(new StorageLayout[]{})

		);

//		this.vertexArrayObject = new VertexArrayObject(context);
//		this.vertexBuffer = Buffer.BufferAllocator.createBuffer(context).writable().vertexBuffer().vertexBuffer().allocate(lineCube.getVertices().length * 4L);
//		this.indexBuffer = Buffer.BufferAllocator.createBuffer(context).writable().indexBuffer().indexBuffer().allocate(lineCube.getIndices().length * 4L);

//		vertexArrayObject.bind();
//
//		vertexBuffer.putFloat(0, lineCube.getVertices());
//
//		vertexArrayObject.vertexBuffer(0, vertexBuffer, 0, 12);
//		vertexArrayObject.floatAttribute(0, 3, false, 0);
//		vertexArrayObject.attributeBinding(0, 0);
//		vertexArrayObject.enableAttribute(0);
//
//		indexBuffer.putInt(0, lineCube.getIndices());
//		vertexArrayObject.elementBuffer(indexBuffer);
//		vertexArrayObject.unbind();

//		AbstractUniforms uniforms = pipeline.getUniforms();
//
//		uniforms.createUniform("color");
//		uniforms.createUniform("centerPos");
//		uniforms.createUniform("viewMatrix");
//		uniforms.createUniform("projectionMatrix");

//		vertexBuffer.unmap();
//		indexBuffer.unmap();
	}

	@Override
	public void render(Renderer renderer, CommandBuffer commandBuffer, int currentFrame, float deltaTime) {
		Scene scene = renderer.application.getCurrentScene();

		pipeline.bindPipeline(false);

//		uniforms.setUniform("viewMatrix", scene.getCamera().getViewMatrix());
//		uniforms.setUniform("projectionMatrix", scene.getMatrix().getProjMatrix());

//		vertexArrayObject.bind();

		//uniforms.setUniform("color", notVisibleColor.div().vec3f());
		for(Light light : scene.getLights()) {
			drawCube(light.getPosition(), new Vector3f(1, 1, 1), commandBuffer);
		}

//		for(Entity entity : scene.getEntities()) {
//			if(entity.getComponent(ModelComponent.class) != null) {
//				for(MeshData meshData : entity.getComponent(ModelComponent.class).getModel().getMeshData()) {
//					TransformComponent tComponent = entity.getComponent(TransformComponent.class);
//
//					Matrix4f matrix4f = new Matrix4f(tComponent.getTransformationMatrix());
//					matrix4f.translate(meshData.getAabb().getCenter());
//					matrix4f.scale(meshData.getAabb().getSize().mul(0.5f, new Vector3f()));
//					drawCube(matrix4f);
//				}
//			}
//		}
	}

	private void drawCube(Vector3f position, Vector3f scale, CommandBuffer commandBuffer) {
		//uniforms.setUniform("centerPos", new Matrix4f().identity().translate(position).scale(scale));
		//commandBuffer.draw(this, lineCube.getIndices().length);
	}

	private void drawCube(Matrix4f modelMat, CommandBuffer commandBuffer) {
		//uniforms.setUniform("centerPos", modelMat);
		//commandBuffer.draw(this, lineCube.getIndices().length);
	}
}
