package dev.xpple.betterconfig.impl;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.xpple.betterconfig.BetterConfig;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Predicate;

public class FabricPlatform implements Platform {
    private static final DynamicCommandExceptionType INVALID_ENUM_EXCEPTION = new DynamicCommandExceptionType(value -> Component.translatable("argument.enum.invalid", value));

    private static final Map<Class<?>, ArgumentType<?>> defaultArguments = ImmutableMap.<Class<?>, ArgumentType<?>>builder()
        .put(boolean.class, BooleanArgument.bool())
        .put(Boolean.class, BooleanArgument.bool())
        .put(double.class, DoubleArgument.doubleArg())
        .put(Double.class, DoubleArgument.doubleArg())
        .put(float.class, FloatArgument.floatArg())
        .put(Float.class, FloatArgument.floatArg())
        .put(int.class, IntegerArgument.integer())
        .put(Integer.class, IntegerArgument.integer())
        .put(long.class, LongArgument.longArg())
        .put(Long.class, LongArgument.longArg())
        .put(String.class, StringArgument.string())
        .build();

    @Override
    public Type getType() {
        return Type.FABRIC;
    }

    @Override
    public Path getConfigsPath(String modId) {
        return BetterConfig.MOD_PATH.resolve(modId).resolve("config.json");
    }

    @Override
    public Class<?> getCommandSourceClass() {
        return SuggestionContext.class;
    }

    @Override
    public DynamicCommandExceptionType invalidEnumException() {
        return INVALID_ENUM_EXCEPTION;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <S> Predicate<S> defaultCommandRequirement() {
        return (Predicate<S>) CommandBox.DEFAULT_ARGUMENT_PREDICATE;
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T> ArgumentType<T> defaultArgumentType(Class<T> type) {
        return (ArgumentType<T>) defaultArguments.get(type);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <S, T extends Enum<T>> SuggestionProvider<S> enumSuggestionProvider(Class<T> type, boolean serverSide) {
        if (serverSide) {
            return (SuggestionProvider<S>) SuggestionProviders.serverOnly((_, _, builder) -> SuggestionContext.suggest(Arrays.stream(type.getEnumConstants()).map(Enum::name), builder));
        } else {
            return (_, builder) -> SuggestionContext.suggest(Arrays.stream(type.getEnumConstants()).map(Enum::name), builder);
        }

    }

    @Override
    public Class<?> getComponentClass() {
        return Component.class;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <P> P stringToComponent(@Nullable String string) {
        return (P) Component.nullToEmpty(string);
    }
}
