package net.ice.relic.common.events;

import net.ice.heirloom.event.Event;
import net.ice.heirloom.event.EventRegistry;
import net.ice.relic.core.ecs.entity.Entity;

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
