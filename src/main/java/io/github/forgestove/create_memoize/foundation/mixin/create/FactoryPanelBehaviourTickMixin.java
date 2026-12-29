package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import io.github.forgestove.create_memoize.CM;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourTickMixin {
	@WrapWithCondition(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;tickStorageMonitor()V")
	)
	private boolean shouldMonitorStorage(FactoryPanelBehaviour panel) {
		// Let Create settle the empty filter once and keep its own promise ticking and dirty callback.
		return !CM.serverConfig.create.factoryGaugeInactivePanelSkip || panel.active || panel.getWorld().isClientSide()
			|| !panel.satisfied || !panel.promisedSatisfied || !panel.getFilter().isEmpty();
	}
}
