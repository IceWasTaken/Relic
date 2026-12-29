package net.iskyla.relic.client.console.register;

import net.iskyla.heirloom.register.Registry;
import net.iskyla.relic.client.console.Console;
import net.iskyla.relic.client.console.nodes.CommandNode;
import net.iskyla.relic.client.console.nodes.LiteralNode;

public class CommandRegistry extends Registry<Command> {

    public CommandNode literal(String name) {
        return Console.root.addChild(new LiteralNode(name));
    }

}
