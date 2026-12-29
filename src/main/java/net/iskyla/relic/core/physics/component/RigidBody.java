package net.iskyla.relic.core.physics.component;

import net.iskyla.relic.core.ecs.component.Component;
import net.iskyla.relic.core.ecs.entity.Entity;
import org.joml.Vector3f;

public class RigidBody extends Component {

	private final Vector3f velocity = new Vector3f();
	private final Vector3f force = new Vector3f();

	public boolean useGravity = false;
	public float mass = poundsToKilograms(1f);


	@Override
	public void update(Entity entity, float deltaTime) {

	}

	public void addForce(Vector3f force) {
		force.add(force);
	}

	//not beating the dumb 'merican allegations
	public static float poundsToKilograms(float pounds) {
		return pounds / 2.205f;
	}
}
