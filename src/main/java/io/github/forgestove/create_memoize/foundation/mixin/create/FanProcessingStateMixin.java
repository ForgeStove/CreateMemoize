package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.FanProcessingStates;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(FanProcessing.class)
public abstract class FanProcessingStateMixin {
	@WrapMethod(method = "canProcess")
	private static boolean cachedCanProcess(ItemEntity entity, FanProcessingType type, Operation<Boolean> original) {
		if (!CM.serverConfig.create.fanProcessingTimer) {
			FanProcessingStates.flush(entity);
			return original.call(entity, type);
		}
		var state = FanProcessingStates.get(entity);
		if (state.type() == type) return state.time() >= 0;
		return original.call(entity, type);
	}
	@WrapMethod(method = "decrementProcessingTime")
	private static int cachedDecrement(ItemEntity entity, FanProcessingType type, Operation<Integer> original) {
		if (!CM.serverConfig.create.fanProcessingTimer) {
			FanProcessingStates.flush(entity);
			return original.call(entity, type);
		}
		var state = FanProcessingStates.get(entity);
		if (state.type() != type) state.reset(entity, type);
		return state.decrement();
	}
}
