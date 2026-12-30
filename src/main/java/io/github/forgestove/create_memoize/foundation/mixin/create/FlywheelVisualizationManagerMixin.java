package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.world.level.LevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(VisualizationManagerImpl.class)
public abstract class FlywheelVisualizationManagerMixin {
	@Inject(method = "supportsVisualization", at = @At("HEAD"), cancellable = true)
	private static void skipVirtualRenderWorld(@Nullable LevelAccessor level, CallbackInfoReturnable<Boolean> cir) {
		if (CM.clientConfig.contraptions.contraptionMemoryLeakFix && level instanceof VirtualRenderWorld) cir.setReturnValue(false);
	}
}
