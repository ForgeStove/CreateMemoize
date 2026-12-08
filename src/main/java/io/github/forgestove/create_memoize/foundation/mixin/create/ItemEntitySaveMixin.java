package io.github.forgestove.create_memoize.foundation.mixin.create;
import io.github.forgestove.create_memoize.foundation.util.FanProcessingStates;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Entity.class)
public abstract class ItemEntitySaveMixin {
	@Inject(method = "save", at = @At("HEAD"))
	private void writeFanProcessingState(CompoundTag nbt, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof ItemEntity item) FanProcessingStates.writeBack(item);
	}
}
