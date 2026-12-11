package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.google.common.cache.Cache;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.LogisticsSummaryCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;
@Mixin(LogisticsManager.class)
public abstract class LogisticsManagerSummaryCacheMixin {
	@Inject(method = "getSummaryOfNetwork", at = @At("HEAD"), cancellable = true)
	private static void readCachedSummary(UUID freqId, boolean accurate, CallbackInfoReturnable<InventorySummary> cir) {
		if (!CM.serverConfig.create.factoryGaugeSummaryCache) return;
		Cache<UUID, InventorySummary> cache = accurate ? LogisticsManager.ACCURATE_SUMMARIES : LogisticsManager.SUMMARIES;
		if (cache.getIfPresent(freqId) != null) {
			LogisticsSummaryCache.clearPending();
			return;
		}
		InventorySummary cached = LogisticsSummaryCache.lookup(freqId, accurate);
		if (cached == null) return;
		LogisticsSummaryCache.clearPending();
		cache.put(freqId, cached);
		cir.setReturnValue(cached);
	}
	@Inject(method = "getSummaryOfNetwork", at = @At("RETURN"))
	private static void storeSummary(UUID freqId, boolean accurate, CallbackInfoReturnable<InventorySummary> cir) {
		if (!CM.serverConfig.create.factoryGaugeSummaryCache) return;
		LogisticsSummaryCache.end(freqId, accurate, cir.getReturnValue());
	}
}
