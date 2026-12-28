package net.ice.relic.client.console.commands;

import net.ice.curio.system.SystemInfo;
import net.ice.heirloom.register.autoregister.AutoRegister;
import net.ice.relic.client.console.register.Command;
import net.ice.relic.client.console.register.CommandRegistry;

@AutoRegister
public class ShowCommands implements Command {

    @Override
    public void register(CommandRegistry registry) {
        registry.literal("show memory used").setActivity((ctx, args) -> SystemInfo.logUsedMemory());
        registry.literal("show memory unused").setActivity((ctx, args) -> SystemInfo.logUnusedMemory());
    }
}
