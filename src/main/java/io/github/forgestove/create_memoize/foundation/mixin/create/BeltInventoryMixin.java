package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(BeltInventory.class)
public abstract class BeltInventoryMixin {
	// Keep the segment method intact so add-ons can also search for lower processors.
	@WrapOperation(
		method = "getBeltProcessingAtSegment",
		at = @At(
			value = "INVOKE",
			target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/BlockEntityBehaviour;get(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/foundation/blockEntity/behaviour/BehaviourType;)Lcom/simibubi/create/foundation/blockEntity/behaviour/BlockEntityBehaviour;"
		),
		require = 0
	)
	private BlockEntityBehaviour fastSegmentLookup(
		BlockGetter level, BlockPos pos, BehaviourType<?> type, Operation<BlockEntityBehaviour> original
	) {
		if (CM.serverConfig.create.beltOptimization && level != null && !level.getBlockState(pos).hasBlockEntity()) return null;
		return original.call(level, pos, type);
	}
	// The first call handles locked stacks and must still run to release them if the processor was removed.
	@WrapOperation(
		method = "handleBeltProcessingAndCheckIfRemoved",
		at = @At(
			value = "INVOKE",
			target = "Lcom/simibubi/create/content/kinetics/belt/transport/BeltInventory;getTransportedItemStackHandlerAtSegment(I)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour;",
			ordinal = 1
		),
		require = 0
	)
	private TransportedItemStackHandlerBehaviour skipEmptySegment(
		BeltInventory inventory, int segment, Operation<TransportedItemStackHandlerBehaviour> original,
		@Local(ordinal = 0) BeltProcessingBehaviour processor
	) {
		if (CM.serverConfig.create.beltOptimization && processor == null) return null;
		return original.call(inventory, segment);
	}
	// Reuse Create's early continue before ItemStack.copy(), without assuming the belt is sorted.
	@ModifyExpressionValue(
		method = "applyToEachWithin",
		at = @At(value = "INVOKE", target = "Ljava/util/List;contains(Ljava/lang/Object;)Z"),
		require = 0
	)
	private boolean skipOutOfRangeCopy(
		boolean removed,
		@Local(argsOnly = true, ordinal = 0) float position,
		@Local(argsOnly = true, ordinal = 1) float maxDistanceToPosition,
		@Local TransportedItemStack transported
	) {
		return removed || CM.serverConfig.create.beltOptimization && Math.abs(position - transported.beltPosition) >= maxDistanceToPosition;
	}
}
