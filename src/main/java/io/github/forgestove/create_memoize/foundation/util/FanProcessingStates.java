package io.github.forgestove.create_memoize.foundation.util;
import com.google.common.collect.MapMaker;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
public final class FanProcessingStates {
	private static final Map<ItemEntity, State> STATES = new MapMaker().weakKeys().makeMap();
	private FanProcessingStates() {}
	public static @Nullable State get(ItemEntity entity) {
		return STATES.get(entity);
	}
	public static void remember(ItemEntity entity, FanProcessingType type, int time) {
		if (matches(processing(entity), type, time)) STATES.put(entity, new State(type, time));
	}
	public static void invalidate(ItemEntity entity) {
		if (STATES.containsKey(entity)) STATES.remove(entity);
	}
	public static void flush(ItemEntity entity) {
		// Avoid taking a write lock for unrelated items during saves.
		if (!STATES.containsKey(entity)) return;
		State state = STATES.remove(entity);
		if (state == null || state.time == state.initialTime) return;
		// A different mod may have removed or replaced Create's processing data.
		CompoundTag processing = processing(entity);
		if (matches(processing, state.type, state.initialTime)) processing.putInt("Time", state.time);
	}
	private static CompoundTag processing(ItemEntity entity) {
		return entity.getPersistentData().getCompound("CreateData").getCompound("Processing");
	}
	private static boolean matches(CompoundTag processing, FanProcessingType type, int time) {
		return processing.contains("Time") && processing.getInt("Time") == time
			&& processing.contains("Type") && AllFanProcessingTypes.parseLegacy(processing.getString("Type")) == type;
	}
	public static final class State {
		private final FanProcessingType type;
		private final int initialTime;
		private int time;
		private State(FanProcessingType type, int time) {
			this.type = type;
			this.initialTime = this.time = time;
		}
		public FanProcessingType type() {
			return type;
		}
		public int time() {
			return time;
		}
		public int decrement() {
			return --time;
		}
	}
}
