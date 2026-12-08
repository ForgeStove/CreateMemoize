package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
@Mixin(BeltInventory.class)
public abstract class BeltInventoryMixin {
	@Final @Shadow BeltBlockEntity belt;
	@Shadow boolean beltMovementPositive;
	@Final @Shadow List<TransportedItemStack> toInsert;
	@Final @Shadow List<TransportedItemStack> toRemove;
	@Final @Shadow private List<TransportedItemStack> items;
	@Shadow
	protected abstract BeltProcessingBehaviour getBeltProcessingAtSegment(int segment);
	@Shadow
	protected abstract TransportedItemStackHandlerBehaviour getTransportedItemStackHandlerAtSegment(int segment);
	@WrapMethod(method = "getBeltProcessingAtSegment")
	private BeltProcessingBehaviour fastSegmentLookup(int segment, Operation<BeltProcessingBehaviour> original) {
		if (!CM.serverConfig.create.beltOptimization) return original.call(segment);
		Level level = belt.getLevel();
		if (level == null) return original.call(segment);
		BlockPos pos = BeltHelper.getPositionForOffset(belt, segment).above(2);
		if (!level.getBlockState(pos).hasBlockEntity()) return null;
		return BlockEntityBehaviour.get(level, pos, BeltProcessingBehaviour.TYPE);
	}
	@WrapMethod(method = "handleBeltProcessingAndCheckIfRemoved")
	private boolean reorderLookup(TransportedItemStack currentItem, float nextOffset, boolean noMovement, Operation<Boolean> original) {
		if (!CM.serverConfig.create.beltOptimization) return original.call(currentItem, nextOffset, noMovement);
		var currentSegment = (int) currentItem.beltPosition;
		if (currentItem.locked) {
			BeltProcessingBehaviour processingBehaviour = getBeltProcessingAtSegment(currentSegment);
			TransportedItemStackHandlerBehaviour handler = getTransportedItemStackHandlerAtSegment(currentSegment);
			if (handler == null) return false;
			if (processingBehaviour == null) {
				currentItem.locked = false;
				belt.notifyUpdate();
				return false;
			}
			ProcessingResult result = processingBehaviour.handleHeldItem(currentItem, handler);
			if (result == ProcessingResult.REMOVE) return true;
			if (result == ProcessingResult.HOLD) return false;
			currentItem.locked = false;
			belt.notifyUpdate();
			return false;
		}
		if (noMovement) return false;
		if (currentItem.beltPosition > .5f || beltMovementPositive) {
			var firstUpcomingSegment = (int) (currentItem.beltPosition + (beltMovementPositive ? .5f : -.5f));
			int step = beltMovementPositive ? 1 : -1;
			for (
				int segment = firstUpcomingSegment;
				beltMovementPositive ? segment + .5f <= nextOffset : segment + .5f >= nextOffset;
				segment += step
			) {
				BeltProcessingBehaviour processingBehaviour = getBeltProcessingAtSegment(segment);
				if (processingBehaviour == null) continue;
				TransportedItemStackHandlerBehaviour handler = getTransportedItemStackHandlerAtSegment(segment);
				if (handler == null) continue;
				Level level = belt.getLevel();
				if (level == null) continue;
				if (BeltProcessingBehaviour.isBlocked(level, BeltHelper.getPositionForOffset(belt, segment))) continue;
				ProcessingResult result = processingBehaviour.handleReceivedItem(currentItem, handler);
				if (result == ProcessingResult.REMOVE) return true;
				if (result == ProcessingResult.HOLD) {
					currentItem.beltPosition = segment + .5f + (beltMovementPositive ? 1 / 512f : -1 / 512f);
					currentItem.locked = true;
					belt.notifyUpdate();
					return false;
				}
			}
		}
		return false;
	}
	@WrapMethod(method = "applyToEachWithin")
	private void skipOutOfRangeCopy(
		float position,
		float maxDistanceToPosition,
		Function<TransportedItemStack, TransportedResult> processFunction,
		Operation<Void> original
	) {
		if (!CM.serverConfig.create.beltOptimization) {
			original.call(position, maxDistanceToPosition, processFunction);
			return;
		}
		var dirty = false;
		for (var transported : items) {
			var distance = transported.beltPosition - position;
			if (beltMovementPositive) {
				if (distance >= maxDistanceToPosition) continue;
				if (distance <= -maxDistanceToPosition) break;
			} else {
				if (distance <= -maxDistanceToPosition) continue;
				if (distance >= maxDistanceToPosition) break;
			}
			if (toRemove.contains(transported)) continue;
			var stackBefore = transported.stack.copy();
			var result = processFunction.apply(transported);
			if (result == null || result.didntChangeFrom(stackBefore)) continue;
			dirty = true;
			if (result.hasHeldOutput()) {
				var held = Objects.requireNonNull(result.getHeldOutput());
				held.beltPosition = (int) position + .5f - (beltMovementPositive ? 1 / 512f : -1 / 512f);
				toInsert.add(held);
			}
			toInsert.addAll(result.getOutputs());
			toRemove.add(transported);
		}
		if (dirty) belt.notifyUpdate();
	}
}
