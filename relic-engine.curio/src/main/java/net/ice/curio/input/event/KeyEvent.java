package net.ice.curio.input.event;

import net.ice.curio.input.Input;
import net.ice.curio.input.enums.Key;
import net.ice.heirloom.event.Event;
import net.ice.heirloom.event.EventRegistry;

public record KeyEvent(Key key, Input.Action action) implements Event {

    @Override
    public void register(EventRegistry registry) {
    }
}
