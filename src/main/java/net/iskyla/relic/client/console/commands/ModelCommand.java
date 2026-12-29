package net.iskyla.relic.client.console.commands;

import net.iskyla.heirloom.io.resource.Resource;
import net.iskyla.heirloom.register.autoregister.AutoRegister;
import net.iskyla.relic.client.console.nodes.ArgumentNode;
import net.iskyla.relic.client.console.nodes.CommandNode;
import net.iskyla.relic.client.console.register.Command;
import net.iskyla.relic.client.console.register.CommandRegistry;
import net.iskyla.relic.common.io.ModelLoader;

import static org.lwjgl.assimp.Assimp.aiProcess_PreTransformVertices;

@AutoRegister
public class ModelCommand implements Command {

	@Override
	public void register(CommandRegistry commandRegistry) {
		CommandNode modelCommandNode = commandRegistry.literal("model");

		modelCommandNode
				.literal("load")
				.addArgument(new ArgumentNode.ResourceArgumentNode("resource"))
				.addArgument(new ArgumentNode.BooleanArgumentNode("animated"))
				.setActivity(((ctx, args) -> {
					ctx.getCurrentScene().getModelLoader().loadModel(
							(Resource) args.get("resource"),
							ModelLoader.DEFAULT_FLAGS | (((boolean) args.get("animated")) ? 0 : aiProcess_PreTransformVertices)
					);
				}));
	}


}
