package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import dev.engine_room.flywheel.lib.util.LevelAttached;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Entity.class)
public abstract class EntityClientRemovalMixin {
	@Inject(method = "onClientRemoval", at = @At("HEAD"))
	private void releaseClientContraption(CallbackInfo ci) {
		if (!CM.clientConfig.contraptions.contraptionMemoryLeakFix) return;
		var self = (Entity) (Object) this;
		if (!(self instanceof AbstractContraptionEntity contraptionEntity)) return;
		Contraption contraption = contraptionEntity.getContraption();
		if (contraption == null) return;
		ClientContraption clientContraption = ((ContraptionClientAccessor) contraption).getClientContraption().get();
		if (clientContraption == null) return;
		LevelAttached.invalidateLevel(clientContraption.getRenderLevel());
	}
}
