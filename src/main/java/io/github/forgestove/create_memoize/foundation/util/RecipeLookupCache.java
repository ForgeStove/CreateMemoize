package io.github.forgestove.create_memoize.foundation.util;
import com.google.common.collect.ImmutableCollection;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
public class RecipeLookupCache {
	public static final String FIND = "Lcom/simibubi/create/AllRecipeTypes;find(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;";
	private static final int MAX_SIZE = 512;
	private static final ThreadLocal<State> CACHE = ThreadLocal.withInitial(State::new);
	public static Optional<RecipeHolder<?>> find(
		AllRecipeTypes type, RecipeInput input, Level level, Operation<Optional<RecipeHolder<?>>> original
	) {
		if (level.isClientSide || !(input instanceof SingleRecipeInput || input.getClass() == RecipeWrapper.class && input.size() == 2))
			return original.call(type, input, level);
		var manager = level.getRecipeManager();
		var recipes = manager.getRecipes();
		if (!(recipes instanceof ImmutableCollection<?>)) return original.call(type, input, level);
		var state = CACHE.get();
		// Both reload and replaceRecipes replace the immutable recipe view, even for the same manager.
		if (state.source.get() != recipes) {
			state.source = new WeakReference<>(recipes);
			state.cacheable.clear();
			state.results.clear();
		}
		var stable = state.cacheable.get(type);
		if (stable == null) state.cacheable.put(type, stable = canCache(type, manager));
		if (!stable) return original.call(type, input, level);
		var key = new Key(type, level.dimension(), new StackKey(input.getItem(0)), input.size() == 2 ? new StackKey(input.getItem(1)) : null);
		var cached = state.results.get(key);
		if (cached != null) return cached;
		var result = original.call(type, input, level);
		if (result.isPresent() && manager.byKey(result.get().id()).orElse(null) == result.get())
			state.results.put(key, result);
		return result;
	}
	private static boolean canCache(AllRecipeTypes type, RecipeManager manager) {
		var expected = switch (type) {
			case EMPTYING -> EmptyingRecipe.class;
			case DEPLOYING -> DeployerApplicationRecipe.class;
			case ITEM_APPLICATION -> ItemApplicationRecipe.class;
			case SANDPAPER_POLISHING -> SandPaperPolishingRecipe.class;
			default -> null;
		};
		if (expected == null) return false;
		// A dynamic recipe earlier in the search order could supersede an otherwise valid cached hit.
		for (var holder : manager.getAllRecipesFor(type.getType())) {
			var recipe = holder.value();
			if (recipe.getClass() != expected) return false;
			for (var ingredient : recipe.getIngredients())
				if (ingredient.getClass() != Ingredient.class || ingredient.isCustom()) return false;
		}
		return true;
	}
	private record Key(AllRecipeTypes type, ResourceKey<Level> dimension, StackKey input, StackKey held) {}
	private record StackKey(Item item, int count, DataComponentPatch patch) {
		StackKey(ItemStack stack) {
			this(stack.getItem(), stack.getCount(), stack.getComponentsPatch());
		}
	}
	private static final class State {
		private WeakReference<Collection<RecipeHolder<?>>> source = new WeakReference<>(null);
		private final Map<AllRecipeTypes, Boolean> cacheable = new EnumMap<>(AllRecipeTypes.class);
		private final Map<Key, Optional<RecipeHolder<?>>> results = new LinkedHashMap<>(16, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Key, Optional<RecipeHolder<?>>> eldest) {
				return size() > MAX_SIZE;
			}
		};
	}
}
