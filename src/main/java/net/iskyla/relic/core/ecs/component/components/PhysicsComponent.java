package net.iskyla.relic.core.ecs.component.components;

import net.iskyla.relic.core.ecs.component.Component;
import net.iskyla.relic.core.ecs.entity.Entity;
import org.joml.Vector3f;

@Deprecated
//use rigidbody
public class PhysicsComponent extends Component {

	private Vector3f velocity;
	private float mass = poundsToKilograms(5.0f);

	public PhysicsComponent() {
		velocity = new Vector3f();
	}

	@Override
	public void update(Entity entity, float deltaTime) {

	}

	public Vector3f getVelocity() {
		return velocity;
	}

	public float getMass() {
		return mass;
	}


	public static float poundsToKilograms(float pounds) {
		return pounds / 2.205f;
	}
}
