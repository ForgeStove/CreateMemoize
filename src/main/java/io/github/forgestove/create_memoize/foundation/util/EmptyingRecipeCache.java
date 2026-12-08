package io.github.forgestove.create_memoize.foundation.util;
import com.simibubi.create.AllRecipeTypes;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
public class EmptyingRecipeCache {
	private static final int MAX_SIZE = 512;
	private static final ThreadLocal<State> CACHE = ThreadLocal.withInitial(State::new);
	public static Optional<RecipeHolder<Recipe<SingleRecipeInput>>> find(Level level, ItemStack stack) {
		RecipeManager recipeManager = level.getRecipeManager();
		State state = CACHE.get();
		if (state.recipeManager != recipeManager) {
			state.recipes.clear();
			state.recipeManager = recipeManager;
		}
		var key = new Key(stack.getItem(), stack.getComponentsPatch());
		Optional<RecipeHolder<Recipe<SingleRecipeInput>>> cached = state.recipes.get(key);
		if (cached != null) return cached;
		Optional<RecipeHolder<Recipe<SingleRecipeInput>>> result = AllRecipeTypes.EMPTYING.find(new SingleRecipeInput(stack), level);
		state.recipes.put(key, result);
		return result;
	}
	private record Key(Item item, DataComponentPatch patch) {}
	private static final class State {
		private final Map<Key, Optional<RecipeHolder<Recipe<SingleRecipeInput>>>> recipes = new LinkedHashMap<>(16, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Key, Optional<RecipeHolder<Recipe<SingleRecipeInput>>>> eldest) {
				return size() > MAX_SIZE;
			}
		};
		private RecipeManager recipeManager;
	}
}
