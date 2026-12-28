package net.ice.relic.core.ecs.component.components;

import net.ice.relic.core.ecs.component.Component;
import net.ice.relic.core.ecs.component.Editable;
import net.ice.relic.core.ecs.entity.Entity;
import net.ice.relic.core.rendering.buffers.BufferManager;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//think i'll just bake this component into the normal entity class
@Deprecated
public class TransformComponent extends Component {

	@Editable
	private Vector3f position = new Vector3f(0, 0, 0);

	@Editable
	private Vector3f scale = new Vector3f(1.0f);

	@Editable
	private Quaternionf rotation = new Quaternionf();

	private Matrix4f transformationMatrix = new Matrix4f();



	public TransformComponent() {}

	@Override
	public void update() {
		update(null, 0);
	}

	@Override
	public void update(Entity entity, float deltaTime) {
		//BufferManager.SHOULD_UPDATE_BUFFERS = true;

		transformationMatrix
				.identity()
				.translate(position)
				.rotate(rotation)
				.scale(scale);
	}

	public TransformComponent setPosition(float x, float y, float z) {
		position.set(x, y, z);
		update();
		return this;
	}
	public TransformComponent addPosition(float x, float y, float z) {
		position.add(x, y, z);
		update();
		return this;
	}
	public Vector3f getPosition() {
		return position;
	}

	public TransformComponent setRotation(float x, float y, float z, float w) {
		rotation.set(x, y, z, w);
		update();
		return this;
	}
	public TransformComponent addRotation(float x, float y, float z, float w) {
		rotation.add(x, y, z, w);
		update();
		return this;
	}
	public Quaternionf getRotation() {
		return rotation;
	}

	public TransformComponent setScale(float x, float y, float z) {
		scale.set(x, y, z);
		update();
		return this;
	}
	public TransformComponent addScale(float x, float y, float z) {
		scale.add(x, y, z);
		update();
		return this;
	}
	public Vector3f getScale() {
		return scale;
	}

	public Matrix4f getTransformationMatrix() {
		return transformationMatrix;
	}
}
