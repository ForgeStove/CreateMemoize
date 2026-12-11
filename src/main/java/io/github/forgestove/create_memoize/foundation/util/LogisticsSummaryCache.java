package io.github.forgestove.create_memoize.foundation.util;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.UUID;
public class LogisticsSummaryCache {
	private static final Cache<Key, Entry> CACHE = CacheBuilder.newBuilder().maximumSize(512).build();
	private static final ThreadLocal<Pending> PENDING = new ThreadLocal<>();
	public static InventorySummary lookup(UUID freqId, boolean accurate) {
		Stamp stamp = computeStamp(freqId);
		PENDING.set(new Pending(freqId, accurate, stamp));
		var key = new Key(freqId, accurate);
		if (stamp == null) {
			CACHE.invalidate(key);
			return null;
		}
		Entry entry = CACHE.getIfPresent(key);
		if (entry == null) return null;
		if (!stamp.equals(entry.stamp)) {
			CACHE.invalidate(key);
			return null;
		}
		return entry.value;
	}
	public static void clearPending() {
		PENDING.remove();
	}
	public static void end(UUID freqId, boolean accurate, InventorySummary value) {
		Pending pending = PENDING.get();
		PENDING.remove();
		if (pending == null || !pending.matches(freqId, accurate)) return;
		var key = new Key(freqId, accurate);
		Stamp stamp = pending.stamp;
		if (stamp == null || value == null || value == InventorySummary.EMPTY) {
			CACHE.invalidate(key);
			return;
		}
		CACHE.put(key, new Entry(stamp, value));
	}
	private static Stamp computeStamp(UUID freqId) {
		var sum = 0x9E3779B97F4A7C15L;
		long xor = 0;
		var count = 0;
		for (LogisticallyLinkedBehaviour link : LogisticallyLinkedBehaviour.getAllPresent(freqId, false)) {
			long hash = mix(link.linkId);
			hash = mix(hash * 31 + link.redstonePower);
			if (link.blockEntity instanceof PackagerLinkBlockEntity linkBE) {
				PackagerBlockEntity packager = linkBE.getPackager();
				if (packager != null) {
					IItemHandler inventory = packager.targetInventory.getInventory();
					if (inventory == null) hash = mix(hash * 31);
					else if (inventory instanceof VersionedInventoryWrapper versioned) {
						hash = mix(hash * 31 + versioned.getId());
						hash = mix(hash * 31 + versioned.getVersion());
						IdentifiedInventory identified = packager.targetInventory.getIdentifiedInventory();
						if (identified != null && identified.identifier() != null)
							hash = mix(hash * 31 + identified.identifier().hashCode());
					} else return null;
				}
			}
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
	private record Entry(Stamp stamp, InventorySummary value) {}
	private record Stamp(long sum, long xor, int count) {}
	private record Pending(UUID freqId, boolean accurate, Stamp stamp) {
		boolean matches(UUID freqId, boolean accurate) {
			return this.freqId.equals(freqId) && this.accurate == accurate;
		}
	}
}
