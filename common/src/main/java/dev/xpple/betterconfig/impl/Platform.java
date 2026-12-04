package dev.xpple.betterconfig.impl;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.ServiceLoader;
import java.util.function.Predicate;

public interface Platform {
    Type getType();

    Path getConfigsPath(String modId);

    Class<?> getCommandSourceClass();

    DynamicCommandExceptionType invalidEnumException();

    <S> Predicate<S> defaultCommandRequirement();

    @Nullable
    <T> ArgumentType<T> defaultArgumentType(Class<T> type);

    <S, T extends Enum<T>> SuggestionProvider<S> enumSuggestionProvider(Class<T> type, boolean serverSide);

    Class<?> getComponentClass();

    <P> P stringToComponent(@Nullable String string);

    Platform current = ServiceLoader.load(Platform.class, Platform.class.getClassLoader()).iterator().next();

    enum Type {
        FABRIC,
        PAPER,
    }
}
