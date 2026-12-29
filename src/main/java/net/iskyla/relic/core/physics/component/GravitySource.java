package net.iskyla.relic.core.physics.component;

import net.iskyla.relic.core.ecs.component.Component;
import net.iskyla.relic.core.ecs.component.components.TransformComponent;
import net.iskyla.relic.core.ecs.entity.Entity;
import net.iskyla.relic.core.scene.Scene;
import org.joml.Vector3f;

public class GravitySource extends Component {

	private final float gConstant = 1f;
	private final float mass = 1f;

	@Override
	public void update(Scene scene, Entity entity, float deltaTime) {
		TransformComponent transformComponent = entity.getComponent(TransformComponent.class);

		for(Entity other : scene.getEntities()) {
			RigidBody rigidBody = other.getComponent(RigidBody.class);
			TransformComponent otherTransform = other.getComponent(TransformComponent.class);
			if(rigidBody == null || otherTransform == null) {
				continue;
			}

			Vector3f sourcePos = new Vector3f(otherTransform.getPosition());
			Vector3f targetPos = new Vector3f(transformComponent.getPosition());
			Vector3f direction = new Vector3f();

			targetPos.sub(sourcePos, direction).normalize();

			float distance = sourcePos.distance(targetPos);

			rigidBody.addForce(new Vector3f(direction).mul((gConstant * mass) / (distance * distance)));
		}
	}
}
