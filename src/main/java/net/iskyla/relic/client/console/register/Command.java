package net.iskyla.relic.client.console.register;

import net.iskyla.heirloom.register.autoregister.Registerable;

public interface Command extends Registerable<Command, CommandRegistry> {

    @Override
    void register(CommandRegistry commandRegistry);

}