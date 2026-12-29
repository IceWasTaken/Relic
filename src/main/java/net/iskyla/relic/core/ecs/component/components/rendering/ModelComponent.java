package net.iskyla.relic.core.ecs.component.components.rendering;

import net.iskyla.relic.core.ecs.component.Component;
import net.iskyla.relic.core.ecs.entity.Entity;
import net.iskyla.relic.core.model.Model;

public class ModelComponent extends Component {

	private Model model;

	public ModelComponent(Model model) {
		this.model = model;
	}

	public void setModel(Model model) {
		this.model = model;
	}

	public Model getModel() {
		return model;
	}

	@Override
	public void update(Entity entity, float deltaTime) {

	}
}
