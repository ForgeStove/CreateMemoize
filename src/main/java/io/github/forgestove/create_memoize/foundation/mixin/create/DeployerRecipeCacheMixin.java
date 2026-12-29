package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.RecipeLookupCache;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
@Mixin(DeployerBlockEntity.class)
public abstract class DeployerRecipeCacheMixin {
	// Never cache the event result. Sequenced assembly and add-on priorities must run on every search.
	@WrapOperation(method = "checkRecipe", at = @At(value = "INVOKE", target = RecipeLookupCache.FIND))
	private Optional<RecipeHolder<?>> cachedDeployerLookup(
		AllRecipeTypes type, RecipeInput input, Level level, Operation<Optional<RecipeHolder<?>>> original
	) {
		if (!CM.serverConfig.create.deployerRecipeCache) return original.call(type, input, level);
		return RecipeLookupCache.find(type, input, level, original);
	}
}
