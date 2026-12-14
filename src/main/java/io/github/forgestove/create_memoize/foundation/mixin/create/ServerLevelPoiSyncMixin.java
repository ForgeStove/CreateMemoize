package io.github.forgestove.create_memoize.foundation.mixin.create;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;
import java.util.Optional;
@Mixin(ServerLevel.class)
public abstract class ServerLevelPoiSyncMixin {
	@Inject(method = "onBlockStateChange", at = @At("HEAD"), cancellable = true)
	private void syncPoiUpdate(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
		if (!CM.serverConfig.create.contraptionPoiSyncFix) return;
		Optional<Holder<PoiType>> oldPoi = PoiTypes.forState(oldState);
		Optional<Holder<PoiType>> newPoi = PoiTypes.forState(newState);
		if (Objects.equals(oldPoi, newPoi)) {
			ci.cancel();
			return;
		}
		var self = (ServerLevel) (Object) this;
		BlockPos immutable = pos.immutable();
		oldPoi.ifPresent(type -> {
			self.getPoiManager().remove(immutable);
			DebugPackets.sendPoiRemovedPacket(self, immutable);
		});
		newPoi.ifPresent(type -> {
			self.getPoiManager().add(immutable, type);
			DebugPackets.sendPoiAddedPacket(self, immutable);
		});
		ci.cancel();
	}
}
