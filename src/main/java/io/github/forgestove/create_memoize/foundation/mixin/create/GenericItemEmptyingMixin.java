package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.RecipeLookupCache;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
@Mixin(GenericItemEmptying.class)
public abstract class GenericItemEmptyingMixin {
	@WrapOperation(
		method = {"canItemBeEmptied", "emptyItem"}, at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/AllRecipeTypes;find(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"
	)
	)
	private static Optional<RecipeHolder<?>> cachedEmptyingLookup(
		AllRecipeTypes type,
		RecipeInput input,
		Level level,
		Operation<Optional<RecipeHolder<?>>> original
	) {
		if (!CM.serverConfig.recipes.emptyingRecipeCache) return original.call(type, input, level);
		return RecipeLookupCache.find(type, input, level, original);
	}
}
