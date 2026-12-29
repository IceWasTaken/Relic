package net.iskyla.relic.client.console.commands;

import net.iskyla.heirloom.register.autoregister.AutoRegister;
import net.iskyla.relic.client.console.Argument;
import net.iskyla.relic.client.console.nodes.ArgumentNode;
import net.iskyla.relic.client.console.nodes.CommandNode;
import net.iskyla.relic.client.console.register.Command;
import net.iskyla.relic.client.console.register.CommandRegistry;

@AutoRegister
public class CommandCommand implements Command {

	@Override
	public void register(CommandRegistry registry) {
		CommandNode modifyCommandNode = registry
				.literal("command")
				.addArgument(new ArgumentNode<>("index", new Argument.IntegerArgument()))
				.literal("modify");


		modifyCommandNode.literal("instanceCount")
				.addArgument(new ArgumentNode<>("count", new Argument.IntegerArgument()))
				.setActivity((ctx, args) -> {
//					List<StaticCommandBuffer.DrawCommandStruct> commands = StaticCommandBuffer.COMMANDS;
//					StaticCommandBuffer.DrawCommandStruct command = commands.get((Integer) args.get("index"));

				});

	}
}
