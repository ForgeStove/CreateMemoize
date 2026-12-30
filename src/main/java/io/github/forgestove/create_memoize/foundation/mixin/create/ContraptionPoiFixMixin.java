package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.Contraption;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
@Mixin(Contraption.class)
public abstract class ContraptionPoiFixMixin {
	@WrapOperation(
		method = "removeBlocksFromWorld", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/ai/village/poi/PoiTypes;forState(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
	)
	)
	private Optional<Holder<PoiType>> skipUnpairedPoiRestore(
		BlockState state,
		Operation<Optional<Holder<PoiType>>> original,
		@Local(argsOnly = true) Level world,
		@Local(name = "add") BlockPos add
	) {
		if (CM.serverConfig.contraptions.contraptionPoiSyncFix && !world.getBlockState(add).isAir()) return Optional.empty();
		return original.call(state);
	}
}
