package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import io.github.forgestove.create_memoize.CM;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourTickMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void skipInactivePanel(CallbackInfo ci) {
		if (!CM.serverConfig.create.factoryGaugeInactivePanelSkip) return;
		var self = (FactoryPanelBehaviour) (Object) this;
		if (self.getWorld().isClientSide() || self.active) return;
		if (self.panelBE().restocker) self.restockerPromises.tick();
		ci.cancel();
	}
}
