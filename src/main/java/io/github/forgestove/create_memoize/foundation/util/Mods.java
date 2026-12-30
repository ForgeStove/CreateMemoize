package io.github.forgestove.create_memoize.foundation.util;
import io.github.forgestove.create_memoize.CM;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.loading.LoadingModList;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
public enum Mods {
	cm(CM.ID),
	create;
	public final String id;
	Mods() {
		id = name().toLowerCase(Locale.ROOT);
	}
	Mods(String id) {
		this.id = id;
	}
	public ResourceLocation rl(String path) {
		return ResourceLocation.fromNamespaceAndPath(id, path);
	}
	public boolean contains(ItemLike entry) {
		if (!isLoaded()) return false;
		Item asItem = entry.asItem();
		return RegisteredObjectsHelper.getKeyOrThrow(asItem).getNamespace().equals(id);
	}
	public boolean isLoaded() {
		return LoadingModList.get().getModFileById(id) != null;
	}
	public <T> Optional<T> runIfInstalled(Supplier<T> toRun) {
		if (isLoaded()) return Optional.ofNullable(toRun.get());
		return Optional.empty();
	}
	public void executeIfInstalled(Runnable toExecute) {
		if (isLoaded()) toExecute.run();
	}
}
