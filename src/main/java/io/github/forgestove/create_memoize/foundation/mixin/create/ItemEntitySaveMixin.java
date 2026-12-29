package io.github.forgestove.create_memoize.foundation.mixin.create;
import io.github.forgestove.create_memoize.foundation.util.FanProcessingStates;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Entity.class)
public abstract class ItemEntitySaveMixin {
	// Also covers saveAsPassenger and direct snapshots. Flush even if the option just changed.
	@Inject(method = "saveWithoutId", at = @At("HEAD"))
	private void writeFanProcessingState(CompoundTag nbt, CallbackInfoReturnable<CompoundTag> cir) {
		if ((Object) this instanceof ItemEntity item) FanProcessingStates.flush(item);
	}
	@Inject(method = "load", at = @At("HEAD"))
	private void clearFanProcessingState(CompoundTag nbt, CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item) FanProcessingStates.invalidate(item);
	}
}
