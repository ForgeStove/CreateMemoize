package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.Contraption;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(Contraption.class)
public abstract class ContraptionPoiFixMixin {
	@WrapOperation(
		method = "lambda$removeBlocksFromWorld$17",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;execute(Ljava/lang/Runnable;)V")
	)
	private static void runPoiAddImmediately(MinecraftServer server, Runnable task, Operation<Void> original) {
		if (CM.serverConfig.create.contraptionPoiSyncFix) task.run();
		else original.call(server, task);
	}
	@WrapOperation(
		method = "removeBlocksFromWorld", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;markAndNotifyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;II)V"
	)
	)
	private void removeLeftoverPoi(
		Level world,
		BlockPos pos,
		@Nullable LevelChunk chunk,
		BlockState oldState,
		BlockState newState,
		int flags,
		int recursionLeft,
		Operation<Void> original
	) {
		original.call(world, pos, chunk, oldState, newState, flags, recursionLeft);
		if (!CM.serverConfig.create.contraptionPoiSyncFix) return;
		if (!(world instanceof ServerLevel serverLevel)) return;
		if (world.getBlockState(pos) == newState) return;
		if (PoiTypes.forState(oldState).isEmpty() || PoiTypes.forState(world.getBlockState(pos)).isPresent()) return;
		BlockPos immutable = pos.immutable();
		var poiManager = serverLevel.getPoiManager();
		if (poiManager.getType(immutable).isPresent()) poiManager.remove(immutable);
	}
}
