package dev.xpple.betterconfig.mixin;

import com.mojang.brigadier.arguments.ArgumentType;
import dev.xpple.betterconfig.util.WrappedArgumentType;
import net.minecraft.commands.arguments.SerializableArgument;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SerializableArgument.class)
public interface SerializableArgumentMixin {
    @ModifyVariable(method = "castOrThrow", at = @At("HEAD"), argsOnly = true, name = "original")
    private static ArgumentType<?> unwrapWrapped(ArgumentType<?> original) {
        if (original instanceof WrappedArgumentType<?,?> wrapped) {
            return wrapped.getNativeType();
        }

        return original;
    }
}
