package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
@Mixin(SawBlockEntity.class)
public abstract class SawRecipeCacheMixin {
	@Shadow public ProcessingInventory inventory;
	@Unique private WeakReference<List<RecipeHolder<?>>> ccg$source;
	@Unique private List<RecipeHolder<?>> ccg$candidates;
	@Unique private ItemStack ccg$input = ItemStack.EMPTY;
	// Only prune impossible inputs. Create still runs assembly, filters, automation checks and
	// collects a fresh mutable list for add-ons that append their own recipes at RETURN.
	@WrapOperation(method = "getRecipes", at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"))
	private Stream<RecipeHolder<?>> cachedSawCandidates(List<RecipeHolder<?>> recipes, Operation<Stream<RecipeHolder<?>>> original) {
		if (!CM.serverConfig.create.sawRecipeCache) return original.call(recipes);
		var input = inventory.getStackInSlot(0);
		if (ccg$source == null || ccg$source.get() != recipes || !ItemStack.matches(ccg$input, input)) {
			var candidates = new ArrayList<RecipeHolder<?>>();
			for (var holder : recipes) {
				var recipe = holder.value();
				if (recipe.getClass() == CuttingRecipe.class || recipe.getClass() == StonecutterRecipe.class) {
					var ingredients = recipe.getIngredients();
					if (ingredients.isEmpty()) continue;
					var first = ingredients.getFirst();
					if (first.getClass() == Ingredient.class && !first.isCustom() && !first.test(input)) continue;
				}
				candidates.add(holder);
			}
			ccg$source = new WeakReference<>(recipes);
			ccg$input = input.copy();
			ccg$candidates = candidates;
		}
		return original.call(ccg$candidates);
	}
}
