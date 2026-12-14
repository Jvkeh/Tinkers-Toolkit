package net.jvkeh.tinkerstoolkit.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.decoration.Cushion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;


@Mixin(Cushion.class)
public class CushionThunderProtection {

    /**
     * @author Jvkeh
     * @reason Stop cushions being destroyed by lightning
     */
    @Overwrite
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
    }

}
