package io.github.forgestove.create_memoize.foundation.util;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Map;
import java.util.WeakHashMap;
public final class FanProcessingStates {
	private static final Map<ItemEntity, State> STATES = new WeakHashMap<>();
	private FanProcessingStates() {}
	public static State get(ItemEntity entity) {
		State state = STATES.get(entity);
		if (state == null) {
			state = State.load(entity);
			STATES.put(entity, state);
		}
		return state;
	}
	public static void writeBack(ItemEntity entity) {
		if (!CM.serverConfig.create.fanProcessingTimer) return;
		State state = STATES.get(entity);
		if (state != null) state.write(entity);
	}
	public static void flush(ItemEntity entity) {
		State state = STATES.remove(entity);
		if (state != null) state.write(entity);
	}
	public static final class State {
		private FanProcessingType type;
		private ResourceLocation key;
		private int time;
		private static State load(ItemEntity entity) {
			var state = new State();
			CompoundTag nbt = entity.getPersistentData();
			if (!nbt.contains("CreateData")) return state;
			CompoundTag createData = nbt.getCompound("CreateData");
			if (!createData.contains("Processing")) return state;
			CompoundTag processing = createData.getCompound("Processing");
			state.type = AllFanProcessingTypes.parseLegacy(processing.getString("Type"));
			state.time = processing.getInt("Time");
			if (state.type != null) state.key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(state.type);
			return state;
		}
		public FanProcessingType type() {
			return type;
		}
		public int time() {
			return time;
		}
		public void reset(ItemEntity entity, FanProcessingType type) {
			this.type = type;
			key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
			int modifier = (entity.getItem().getCount() - 1) / 16 + 1;
			time = AllConfigs.server().kinetics.fanProcessingTime.get() * modifier + 1;
			write(entity);
		}
		public int decrement() {
			return --time;
		}
		private void write(ItemEntity entity) {
			if (key == null) return;
			CompoundTag nbt = entity.getPersistentData();
			CompoundTag createData = nbt.getCompound("CreateData");
			nbt.put("CreateData", createData);
			CompoundTag processing = createData.getCompound("Processing");
			createData.put("Processing", processing);
			processing.putString("Type", key.toString());
			processing.putInt("Time", time);
		}
	}
}
