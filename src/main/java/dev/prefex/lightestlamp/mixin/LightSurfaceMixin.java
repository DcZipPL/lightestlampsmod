package dev.prefex.lightestlamp.mixin;

import java.util.function.Predicate;
import dev.prefex.lightestlamp.blocks.LightAirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Heightmap.Types.class)
abstract class LightSurfaceMixin {
    @Inject(method = "isOpaque", at = @At("RETURN"), cancellable = true)
    private void lightestlamp$ignoreManagedLightInSurface(CallbackInfoReturnable<Predicate<BlockState>> cir) {
        Object type = this;
        if (type != Heightmap.Types.WORLD_SURFACE && type != Heightmap.Types.WORLD_SURFACE_WG) return;
        Predicate<BlockState> vanilla = cir.getReturnValue();
        cir.setReturnValue(state -> !(state.getBlock() instanceof LightAirBlock) && vanilla.test(state));
    }
}
