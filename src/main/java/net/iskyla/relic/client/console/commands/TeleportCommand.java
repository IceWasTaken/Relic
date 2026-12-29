package net.iskyla.relic.client.console.commands;

import net.iskyla.heirloom.register.autoregister.AutoRegister;
import net.iskyla.relic.client.console.Argument;
import net.iskyla.relic.client.console.nodes.ArgumentNode;
import net.iskyla.relic.client.console.register.Command;
import net.iskyla.relic.client.console.register.CommandRegistry;

@AutoRegister
public class TeleportCommand implements Command {

    @Override
    public void register(CommandRegistry registry) {
        registry.literal("tp")
                .addArgument(new ArgumentNode<>("x", new Argument.FloatArgument()))
                .addArgument(new ArgumentNode<>("y", new Argument.FloatArgument()))
                .addArgument(new ArgumentNode<>("z", new Argument.FloatArgument()))
                .setActivity((ctx, args) -> {
                    ctx.getCurrentScene().getCamera().setPosition(
                            (Float) args.get("x"),
                            (Float) args.get("y"),
                            (Float) args.get("z")
                    );
                });
    }

}
