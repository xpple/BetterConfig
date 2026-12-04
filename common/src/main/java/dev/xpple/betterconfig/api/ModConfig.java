package dev.xpple.betterconfig.api;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.Set;

/// @param <P> the chat component type: [net.minecraft.network.chat.Component] on Fabric
///           and [net.kyori.adventure.text.Component] on Paper
public interface ModConfig<P> {
    /// Get the identifier of the mod of this configuration.
    /// @return the mod's identifier
    String getModId();

    /// Get the class where all the configurations for this mod are defined.
    /// @return the class with all configurations
    Class<?> getConfigsClass();

    /// Get the path where the configurations for this mod are stored.
    /// @return the path
    Path getConfigsPath();

    /// Get all registered command aliases for this mod.
    /// @return the set of registered command aliases.
    Set<String> getCommandAliases();

    /// Get the side that the mod config will be modifiable from via a command.
    /// @return the side
    ModConfigSide getSide();

    /// Get the default (initial) value for a config. Note that the returned value is a
    /// deep copy of the config's default value.
    /// @param config the config's key
    /// @return (a deep copy of) the default value
    /// @throws IllegalArgumentException when there is no config associated to this key
    Object getDefault(String config);

    /// Get the comment for a config.
    /// @param config the config's key
    /// @return the config comment or `null` if none has been configured
    /// @throws IllegalArgumentException when there is no config associated to this key
    @Nullable P getComment(String config);

    /// Get the custom name for a config.
    /// @param config the config's key
    /// @return the custom name or `null` if none has been configured
    /// @throws IllegalArgumentException when there is no config associated to this key
    @Nullable String getCustomName(String config);

    /// Get a config value based on the key.
    /// @param config the config's key
    /// @return the config value
    /// @throws IllegalArgumentException when there is no config associated to this key
    Object get(String config);

    /// Get the JSON serialised string representation for this config key.
    /// @param config the config's key
    /// @return the string representation
    /// @throws IllegalArgumentException when there is no config associated to this key
    String asString(String config);

    /// Get the chat component representation for this config key.
    /// @param config the config's key
    /// @return the chat component representation
    /// @throws IllegalArgumentException when there is no config associated to this key
    P asComponent(String config);

    /// Reset the value for the config associated with this config key.
    /// @param config the config's key
    /// @throws IllegalArgumentException when there is no config associated to this key
    /// @implNote resetting the config does not use the setter, as some configs do not have
    /// setters. Instead it assigns a deep copy of the config's default value to the config
    /// using reflection.
    void reset(String config);

    /// Set the value for the config associated with this config key.
    /// @param config the config's key
    /// @param value the new value
    /// @throws IllegalArgumentException when there is no setter for this config
    /// @throws CommandSyntaxException when a custom setter has failed to execute
    void set(String config, Object value) throws CommandSyntaxException;

    /// Add a value to the config associated with this config key.
    /// @param config the config's key
    /// @param value the value
    /// @throws IllegalArgumentException when there is no adder for this config
    /// @throws CommandSyntaxException when a custom adder has failed to execute
    void add(String config, Object value) throws CommandSyntaxException;

    /// Put a new mapping to the config associated with this config key.
    /// @param config the config's key
    /// @param key the mapping's key
    /// @param value the mapping's value
    /// @throws IllegalArgumentException when there is no putter for this config
    /// @throws CommandSyntaxException when a custom putter has failed to execute
    void put(String config, Object key, Object value) throws CommandSyntaxException;

    /// Remove a value from the config associated with this config key.
    /// @param config the config's key
    /// @param value the value
    /// @throws IllegalArgumentException when there is no remover for this config
    /// @throws CommandSyntaxException when a custom remover has failed to execute
    void remove(String config, Object value) throws CommandSyntaxException;

    /// Reset all the [Config#temporary()] configs.
    void resetTemporaryConfigs();

    /// Save this configuration.
    /// @return `true` if the configuration was successfully saved, `false` otherwise
    boolean save();

    /// Reload this configuration. Every config field that is not marked as [Config#temporary()]
    /// will be set based on the value in the config file. Temporary configs remain unchanged. No
    /// change hooks will fire.
    void reload();
}
