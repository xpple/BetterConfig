package dev.xpple.betterconfig.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.xpple.betterconfig.impl.AbstractBetterConfigImpl;
import dev.xpple.betterconfig.impl.ModConfigImpl;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.Set;

import static net.minecraft.commands.Commands.*;

public class ConfigCommand extends AbstractConfigCommand<CommandSourceStack, CommandBuildContext, Component> {

    private ConfigCommand() {
        super("config");
    }

    @SuppressWarnings("unchecked")
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {
        Map<String, ModConfigImpl<?, ?, ?>> modConfigs = AbstractBetterConfigImpl.getModConfigs();
        LiteralCommandNode<CommandSourceStack> command = dispatcher.register(new ConfigCommand().create(
            modConfigs.values().stream()
                .filter(modConfig -> modConfig.getSide().isOnServer())
                .map(modConfig -> (ModConfigImpl<CommandSourceStack, CommandBuildContext, Component>) modConfig)
                .toList(),
            buildContext, true).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)));
        for (ModConfigImpl<?, ?, ?> modConfig : modConfigs.values()) {
            Set<String> commandAliases = modConfig.getCommandAliases();
            CommandNode<CommandSourceStack> modCommand = command.getChild(modConfig.getModId());
            if (modCommand == null) {
                continue;
            }
            for (String alias : commandAliases) {
                dispatcher.register(literal(alias).requires(command.getRequirement()).redirect(modCommand));
            }
        }
    }

    @Override
    protected int comment(CommandSourceStack source, String config, Component comment) {
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.comment", "Comment for %s:", config), false);
        source.sendSuccess(() -> comment, false);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int get(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config) {
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.get", "%s is currently set to %s.", config, modConfig.asComponent(config)), false);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int reset(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config) {
        modConfig.reset(config);
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.reset", "%s has been reset to %s.", config, modConfig.asComponent(config)), true);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int set(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config, Object value) throws CommandSyntaxException {
        modConfig.set(config, value);
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.set", "%s has been set to %s.", config, modConfig.asComponent(config)), true);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int add(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config, Object value) throws CommandSyntaxException {
        modConfig.add(config, value);
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.add", "%s has been added to %s.", modConfig.asString(value), config), true);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int put(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config, Object key, Object value) throws CommandSyntaxException {
        modConfig.put(config, key, value);
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.put", "The mapping %s=%s has been added to %s.", modConfig.asString(key), modConfig.asString(value), config), true);
        return Command.SINGLE_SUCCESS;
    }

    @Override
    protected int remove(CommandSourceStack source, ModConfigImpl<CommandSourceStack, CommandBuildContext, Component> modConfig, String config, Object value) throws CommandSyntaxException {
        modConfig.remove(config, value);
        source.sendSuccess(() -> Component.translatableWithFallback("betterconfig.commands.config.remove", "%s has been removed from %s.", modConfig.asString(value), config), true);
        return Command.SINGLE_SUCCESS;
    }
}
