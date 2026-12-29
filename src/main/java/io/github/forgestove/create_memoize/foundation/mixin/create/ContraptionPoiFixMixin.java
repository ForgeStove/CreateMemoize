package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.Contraption;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
@Mixin(Contraption.class)
public abstract class ContraptionPoiFixMixin {
	// Create temporarily restores the old POI to balance markAndNotifyBlock's second removal.
	// NeoForge skips that notification when the position no longer contains the expected air
	// (e.g. waterlogged blocks). Skip only the unmatched restore, not vanilla POI scheduling.
	@ModifyExpressionValue(
		method = "removeBlocksFromWorld",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/village/poi/PoiTypes;forState(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;")
	)
	private Optional<Holder<PoiType>> skipUnpairedPoiRestore(
		Optional<Holder<PoiType>> poi, @Local(argsOnly = true) Level world, @Local(ordinal = 1) BlockPos pos
	) {
		if (poi.isPresent() && CM.serverConfig.create.contraptionPoiSyncFix && world.getBlockState(pos) != Blocks.AIR.defaultBlockState())
			return Optional.empty();
		return poi;
	}
}
