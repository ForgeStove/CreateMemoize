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
		if (state != null && state.type() == type) {
			if (state.time() >= -1) return state.time() >= 0;
			// Only -1 is terminal. Create retries the recipe check for lower values.
			FanProcessingStates.flush(entity);
		}
		return original.call(entity, type);
	}
	@WrapMethod(method = "decrementProcessingTime")
	private static int cachedDecrement(ItemEntity entity, FanProcessingType type, Operation<Integer> original) {
		if (!CM.serverConfig.create.fanProcessingTimer) {
			FanProcessingStates.flush(entity);
			return original.call(entity, type);
		}
		var state = FanProcessingStates.get(entity);
		if (state != null) {
			if (state.type() == type) return state.decrement();
			FanProcessingStates.flush(entity);
		}
		// Let Create initialize or resume the timer, including custom processing types.
		int time = original.call(entity, type);
		FanProcessingStates.remember(entity, type, time);
		return time;
	}
}
