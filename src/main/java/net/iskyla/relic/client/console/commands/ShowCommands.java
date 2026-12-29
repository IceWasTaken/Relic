package net.iskyla.relic.client.console.commands;

import net.iskyla.curio.system.SystemInfo;
import net.iskyla.heirloom.register.autoregister.AutoRegister;
import net.iskyla.relic.client.console.register.Command;
import net.iskyla.relic.client.console.register.CommandRegistry;

@AutoRegister
public class ShowCommands implements Command {

    @Override
    public void register(CommandRegistry registry) {
        registry.literal("show memory used").setActivity((ctx, args) -> SystemInfo.logUsedMemory());
        registry.literal("show memory unused").setActivity((ctx, args) -> SystemInfo.logUnusedMemory());
    }
}
