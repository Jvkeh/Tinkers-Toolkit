package net.jvkeh.tinkerstoolkit.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.jvkeh.tinkerstoolkit.storytellertweaks.StorytellerFlight.STORYTELLER_TAG;


@Mixin(ServerPlayer.class)
public abstract class StorytellerMixin {

    @Unique
    private boolean wasFlying = false;

    @Inject(method = "setGameMode", at = @At("HEAD"))
    private void updateWasFlying(GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        this.wasFlying = player.getAbilities().flying;
    }

    @Inject(method = "setGameMode", at = @At("RETURN"))
    private void onChangeGameMode(GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && this.wasFlying) {
            ServerPlayer player = (ServerPlayer) (Object) this;
            if (player.entityTags().contains(STORYTELLER_TAG)) {
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            }
        }
    }
}
