package net.iskyla.relic.common.events;

import net.iskyla.heirloom.event.Event;
import net.iskyla.heirloom.event.EventRegistry;
import net.iskyla.relic.core.ecs.entity.Entity;

public class EntityEvent {

	public record OnEntityCreate(Entity entity) implements Event {

		@Override
		public void register(EventRegistry registry) {

		}

	}

	public record OnEntityModify(Entity entity) implements Event {

		@Override
		public void register(EventRegistry registry) {

		}

	}
	public record OnEntityDelete(Entity entity) implements Event {

		@Override
		public void register(EventRegistry registry) {

		}

	}

}
