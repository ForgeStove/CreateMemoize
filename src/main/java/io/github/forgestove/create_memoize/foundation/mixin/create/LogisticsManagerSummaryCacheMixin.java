package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.LogisticsSummaryCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.UUID;
import java.util.concurrent.Callable;
@Mixin(LogisticsManager.class)
public abstract class LogisticsManagerSummaryCacheMixin {
	// Keep Create's cache, expiry and error handling. Only check versions on a real miss.
	@ModifyArg(
		method = "getSummaryOfNetwork",
		at = @At(value = "INVOKE", target = "Lcom/google/common/cache/Cache;get(Ljava/lang/Object;Ljava/util/concurrent/Callable;)Ljava/lang/Object;"),
		index = 1
	)
	private static Callable<InventorySummary> cacheSummaryLoader(
		Callable<InventorySummary> loader, @Local(argsOnly = true) UUID freqId, @Local(argsOnly = true) boolean accurate
	) {
		if (!CM.serverConfig.create.factoryGaugeSummaryCache) return loader;
		return () -> LogisticsSummaryCache.get(freqId, accurate, loader);
	}
}
