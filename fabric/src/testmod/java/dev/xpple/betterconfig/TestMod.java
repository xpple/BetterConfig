package dev.xpple.betterconfig;

import com.mojang.util.UUIDTypeAdapter;
import dev.xpple.betterconfig.api.ModConfigBuilder;
import dev.xpple.betterconfig.util.WrappedArgumentType;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.UUID;

public class TestMod implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        // ArgumentTypeRegistry.registerArgumentType(Identifier.fromNamespaceAndPath("testmod", "block"), BlockArgumentType.class, SingletonArgumentInfo.contextFree(BlockArgumentType::block));

        new ModConfigBuilder<CommandSourceStack, CommandBuildContext>("testmod", Configs.class)
            .registerTypeHierarchy(Block.class, new BlockAdapter(), _ -> new WrappedArgumentType.Converted<>(ResourceArgument.resource(Registries.BLOCK)) {
                @Override
                public Block convert(Holder.Reference<?> nativeType) {
                    return (Block) nativeType.value();
                }
            })
            .registerTypeHierarchy(BlockInput.class, new BlockStateAdapter(), BlockStateArgument::block)
            .registerTypeHierarchy((Class<StructureType<?>>) (Class) StructureType.class, new StructureAdapter(), StructureArgumentType::structure)
            .registerType(UUID.class, new UUIDTypeAdapter(), UuidArgument::uuid)
            .registerGlobalChangeHook(event -> BetterConfigCommon.LOGGER.info("{} was updated | old: {}, new: {}", event.config(), event.oldValue(), event.newValue()))
            .registerCommandAlias("testmodconfig")
            .registerCommandAlias("testmodconfig2")
            .build();
    }
}
