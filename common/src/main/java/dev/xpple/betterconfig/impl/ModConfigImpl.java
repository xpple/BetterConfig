package dev.xpple.betterconfig.impl;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xpple.betterconfig.BetterConfigCommon;
import dev.xpple.betterconfig.api.Config;
import dev.xpple.betterconfig.api.GlobalChangeEvent;
import dev.xpple.betterconfig.api.ModConfig;
import dev.xpple.betterconfig.api.ModConfigSide;
import dev.xpple.betterconfig.util.CheckedBiConsumer;
import dev.xpple.betterconfig.util.CheckedConsumer;
import org.jspecify.annotations.Nullable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ModConfigImpl<S, C, P> implements ModConfig<P> {

    private static final Map<Class<?>, Function<?, ArgumentType<?>>> defaultArguments = ImmutableMap.<Class<?>, Function<?, ArgumentType<?>>>builder()
        .put(boolean.class, _ -> BoolArgumentType.bool())
        .put(Boolean.class, _ -> BoolArgumentType.bool())
        .put(double.class, _ -> DoubleArgumentType.doubleArg())
        .put(Double.class, _ -> DoubleArgumentType.doubleArg())
        .put(float.class, _ -> FloatArgumentType.floatArg())
        .put(Float.class, _ -> FloatArgumentType.floatArg())
        .put(int.class, _ -> IntegerArgumentType.integer())
        .put(Integer.class, _ -> IntegerArgumentType.integer())
        .put(long.class, _ -> LongArgumentType.longArg())
        .put(Long.class, _ -> LongArgumentType.longArg())
        .put(String.class, _ -> StringArgumentType.string())
        .build();

    private final Map<String, Field> configs = new HashMap<>();
    private final Map<String, Config> annotations = new HashMap<>();
    private final Map<String, String> customNames = new HashMap<>();
    private final Map<String, Object> defaults = new HashMap<>();
    private final Map<String, Supplier<P>> comments = new HashMap<>();
    private final Map<String, Predicate<S>> conditions = new HashMap<>();
    private final Map<String, Supplier<P>> chatRepresentations = new HashMap<>();
    private final Map<String, CheckedConsumer<Object, CommandSyntaxException>> setters = new HashMap<>();
    private final Map<String, CheckedConsumer<Object, CommandSyntaxException>> adders = new HashMap<>();
    private final Map<String, CheckedBiConsumer<Object, Object, CommandSyntaxException>> putters = new HashMap<>();
    private final Map<String, CheckedConsumer<Object, CommandSyntaxException>> removers = new HashMap<>();
    private final Map<String, BiConsumer<Object, Object>> onChangeCallbacks = new HashMap<>();

    private final String modId;
    private final Class<?> configsClass;
    private final Set<String> commandAliases;
    private final ModConfigSide side;

    private final Gson gson;
    private final Gson inlineGson;
    private final Map<Class<?>, Function<C, ? extends ArgumentType<?>>> arguments;

    private final Consumer<GlobalChangeEvent> globalChangeHook;

    public ModConfigImpl(String modId, Class<?> configsClass, Set<String> commandAliases, ModConfigSide side, Gson gson, Map<Class<?>, Function<C, ? extends ArgumentType<?>>> arguments, Consumer<GlobalChangeEvent> globalChangeHook) {
        this.modId = modId;
        this.configsClass = configsClass;
        this.commandAliases = commandAliases;
        this.side = side;
        this.gson = gson.newBuilder().setPrettyPrinting().create();
        this.inlineGson = gson;
        this.arguments = arguments;
        this.globalChangeHook = globalChangeHook;
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    @Override
    public Class<?> getConfigsClass() {
        return this.configsClass;
    }

    Gson getGson() {
        return this.gson;
    }

    public Map<String, Field> getConfigs() {
        return this.configs;
    }

    public Map<String, Config> getAnnotations() {
        return this.annotations;
    }

    public Map<String, String> getCustomNames() {
        return this.customNames;
    }

    Map<String, Object> getDefaults() {
        return this.defaults;
    }

    public Map<String, Supplier<P>> getComments() {
        return this.comments;
    }

    public Map<String, Predicate<S>> getConditions() {
        return this.conditions;
    }

    public Map<String, Supplier<P>> getChatRepresentations() {
        return this.chatRepresentations;
    }

    public Map<String, CheckedConsumer<Object, CommandSyntaxException>> getSetters() {
        return this.setters;
    }

    public Map<String, CheckedConsumer<Object, CommandSyntaxException>> getAdders() {
        return this.adders;
    }

    public Map<String, CheckedBiConsumer<Object, Object, CommandSyntaxException>> getPutters() {
        return this.putters;
    }

    public Map<String, CheckedConsumer<Object, CommandSyntaxException>> getRemovers() {
        return this.removers;
    }

    Map<String, BiConsumer<Object, Object>> getOnChangeCallbacks() {
        return this.onChangeCallbacks;
    }

    Consumer<GlobalChangeEvent> getGlobalChangeHook() {
        return this.globalChangeHook;
    }

    @SuppressWarnings("unchecked")
    public Function<C, ? extends ArgumentType<?>> getArgument(Class<?> type) {
        return this.arguments.getOrDefault(type, (Function<C, ? extends ArgumentType<?>>) defaultArguments.get(type));
    }

    @Override
    public Path getConfigsPath() {
        return Platform.current.getConfigsPath(this.modId);
    }

    @Override
    public Set<String> getCommandAliases() {
        return Collections.unmodifiableSet(commandAliases);
    }

    @Override
    public ModConfigSide getSide() {
        return this.side;
    }

    @Override
    public Object getDefault(String config) {
        Field field = this.configs.get(config);
        if (field == null) {
            throw new IllegalArgumentException();
        }
        return this.deepCopy(this.defaults.get(config), field.getGenericType());
    }

    @Override
    public @Nullable P getComment(String config) {
        if (!this.configs.containsKey(config)) {
            throw new IllegalArgumentException();
        }
        Supplier<P> comment = this.comments.get(config);
        if (comment == null) {
            return null;
        }
        return comment.get();
    }

    @Override
    public @Nullable String getCustomName(String config) {
        if (!this.configs.containsKey(config)) {
            throw new IllegalArgumentException();
        }
        return this.customNames.get(config);
    }

    @Override
    public Object get(String config) {
        Field field = this.configs.get(config);
        if (field == null) {
            throw new IllegalArgumentException();
        }
        try {
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String asString(String config) {
        Object value = this.get(config);
        return this.asString(value);
    }

    public String asString(Object value) {
        return this.inlineGson.toJson(value);
    }

    @Override
    public P asComponent(String config) {
        Object value = this.get(config);
        Supplier<P> chatRepresentation = this.chatRepresentations.get(config);
        if (chatRepresentation == null) {
            return Platform.current.stringToComponent(this.asString(value));
        }
        return chatRepresentation.get();
    }

    @Override
    public void reset(String config) {
        Field field = this.configs.get(config);
        if (field == null) {
            throw new IllegalArgumentException();
        }
        try {
            BetterConfigInternals.onChange(this, field, () -> field.set(null, this.deepCopy(this.defaults.get(config), field.getGenericType())), this.onChangeCallbacks.get(config));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        this.save();
    }

    @Override
    public void set(String config, Object value) throws CommandSyntaxException {
        CheckedConsumer<Object, CommandSyntaxException> setter = this.setters.get(config);
        if (setter == null) {
            throw new IllegalArgumentException();
        }
        setter.accept(value);
        this.save();
    }

    @Override
    public void add(String config, Object value) throws CommandSyntaxException {
        CheckedConsumer<Object, CommandSyntaxException> adder = this.adders.get(config);
        if (adder == null) {
            throw new IllegalArgumentException();
        }
        adder.accept(value);
        this.save();
    }

    @Override
    public void put(String config, Object key, Object value) throws CommandSyntaxException {
        CheckedBiConsumer<Object, Object, CommandSyntaxException> putter = this.putters.get(config);
        if (putter == null) {
            throw new IllegalArgumentException();
        }
        putter.accept(key, value);
        this.save();
    }

    @Override
    public void remove(String config, Object value) throws CommandSyntaxException {
        CheckedConsumer<Object, CommandSyntaxException> remover = this.removers.get(config);
        if (remover == null) {
            throw new IllegalArgumentException();
        }
        remover.accept(value);
        this.save();
    }

    @Override
    public void resetTemporaryConfigs() {
        for (String config : this.configs.keySet()) {
            Config annotation = this.annotations.get(config);
            if (annotation.temporary() && !annotation.readOnly()) {
                this.reset(config);
            }
        }
    }

    public Class<?> getType(String config) {
        Field field = this.configs.get(config);
        if (field == null) {
            throw new IllegalArgumentException();
        }
        return field.getType();
    }

    public Type[] getParameterTypes(String config) {
        Field field = this.configs.get(config);
        if (field == null) {
            throw new IllegalArgumentException();
        }
        return ((ParameterizedType) field.getGenericType()).getActualTypeArguments();
    }

    Object deepCopy(Object object, Type type) {
        return this.gson.fromJson(this.gson.toJsonTree(object), type);
    }

    @Override
    public boolean save() {
        try (BufferedWriter writer = Files.newBufferedWriter(this.getConfigsPath())) {
            JsonObject root = new JsonObject();
            this.configs.keySet().forEach(config -> {
                if (this.annotations.get(config).temporary()) {
                    return;
                }
                Object value = this.get(config);
                root.add(config, this.gson.toJsonTree(value));
            });
            writer.write(this.gson.toJson(root));
        } catch (IOException e) {
            BetterConfigCommon.LOGGER.error("Could not save config file.", e);
            return false;
        }
        return true;
    }

    @Override
    public void reload() {
        BetterConfigInternals.init(this);
    }
}
