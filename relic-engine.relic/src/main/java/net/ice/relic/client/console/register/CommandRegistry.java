package net.ice.relic.client.console.register;

import net.ice.heirloom.register.Registry;
import net.ice.relic.client.console.Console;
import net.ice.relic.client.console.nodes.CommandNode;
import net.ice.relic.client.console.nodes.LiteralNode;

public class CommandRegistry extends Registry<Command> {

    public CommandNode literal(String name) {
        return Console.root.addChild(new LiteralNode(name));
    }

}
