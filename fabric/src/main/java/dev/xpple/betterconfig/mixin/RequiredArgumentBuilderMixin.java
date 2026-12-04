package dev.xpple.betterconfig.mixin;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.xpple.betterconfig.util.WrappedArgumentType;
import net.minecraft.commands.suggestions.SuggestionProviders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RequiredArgumentBuilder.class)
public abstract class RequiredArgumentBuilderMixin {
    @Shadow
    public abstract RequiredArgumentBuilder<?, ?> suggests(SuggestionProvider<?> provider);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void setSuggestionsForWrapped(String name, ArgumentType<?> type, CallbackInfo ci) {
        if (type instanceof WrappedArgumentType<?, ?> wrapped) {
            this.suggests(SuggestionProviders.serverOnly((_, context, builder) -> wrapped.listSuggestions(context, builder)));
        }
    }
}
