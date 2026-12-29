package io.github.forgestove.create_memoize.foundation.util;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
public class LogisticsSummaryCache {
	private static final Cache<Key, Entry> CACHE = CacheBuilder.newBuilder()
		.maximumSize(512).expireAfterWrite(1, TimeUnit.MINUTES).build();
	public static InventorySummary get(UUID freqId, boolean accurate, Callable<InventorySummary> loader) throws Exception {
		var key = new Key(freqId, accurate);
		var stamp = computeStamp(freqId);
		if (stamp == null) {
			CACHE.invalidate(key);
			return loader.call();
		}
		var entry = CACHE.getIfPresent(key);
		if (entry != null) {
			// Create deducts orders directly from its accurate summary before the next refresh.
			if (stamp.equals(entry.stamp) && entry.total == entry.value.getTotalCount()) return entry.value;
			CACHE.invalidate(key);
		}
		var value = loader.call();
		// The total stops tracking changes at the infinite-stock threshold.
		if (value != null && value != InventorySummary.EMPTY && value.getTotalCount() < BigItemStack.INF)
			CACHE.put(key, new Entry(stamp, value, value.getTotalCount()));
		return value;
	}
	private static Stamp computeStamp(UUID freqId) {
		var sum = 0x9E3779B97F4A7C15L;
		long xor = 0;
		var count = 0;
		for (LogisticallyLinkedBehaviour link : LogisticallyLinkedBehaviour.getAllPresent(freqId, false)) {
			// Add-ons such as Stock Bridge can supply their own summary without changing a
			// packager inventory. An unknown contributor makes the entire network uncacheable.
			if (link.getClass() != LogisticallyLinkedBehaviour.class || link.blockEntity.getClass() != PackagerLinkBlockEntity.class)
				return null;
			PackagerBlockEntity packager = ((PackagerLinkBlockEntity) link.blockEntity).getPackager();
			if (packager == null || packager.getClass() != PackagerBlockEntity.class) return null;
			IItemHandler inventory = packager.targetInventory.getInventory();
			if (inventory == null || inventory.getClass() != VersionedInventoryWrapper.class) return null;
			var versioned = (VersionedInventoryWrapper) inventory;
			long hash = mix(link.linkId);
			hash = mix(hash * 31 + link.redstonePower);
			hash = mix(hash * 31 + versioned.getId());
			hash = mix(hash * 31 + versioned.getVersion());
			IdentifiedInventory identified = packager.targetInventory.getIdentifiedInventory();
			if (identified != null && identified.identifier() != null)
				hash = mix(hash * 31 + identified.identifier().hashCode());
			sum += hash;
			xor ^= Long.rotateLeft(hash, 17) + count;
			count++;
		}
		return new Stamp(sum, xor, count);
	}
	private static long mix(long value) {
		value ^= value >>> 33;
		value *= 0xFF51AFD7ED558CCDL;
		value ^= value >>> 33;
		value *= 0xC4CEB9FE1A85EC53L;
		value ^= value >>> 33;
		return value;
	}
	private record Key(UUID freqId, boolean accurate) {}
	private record Entry(Stamp stamp, InventorySummary value, int total) {}
	private record Stamp(long sum, long xor, int count) {}
}
