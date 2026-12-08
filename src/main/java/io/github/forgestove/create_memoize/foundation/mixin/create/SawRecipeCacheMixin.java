package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.google.common.collect.ImmutableList;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Mixin(SawBlockEntity.class)
public abstract class SawRecipeCacheMixin extends BlockBreakingKineticBlockEntity {
	@Shadow public ProcessingInventory inventory;
	@Shadow private FilteringBehaviour filtering;
	@Unique private List<RecipeHolder<? extends Recipe<?>>> ccg$recipes;
	@Unique private ItemStack ccg$input = ItemStack.EMPTY;
	@Unique private ItemStack ccg$filter = ItemStack.EMPTY;
	@Unique private RecipeManager ccg$recipeManager;
	@Unique private boolean ccg$stonecutting;
	public SawRecipeCacheMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@Inject(method = "getRecipes", at = @At("HEAD"), cancellable = true)
	private void readCache(CallbackInfoReturnable<List<RecipeHolder<? extends Recipe<?>>>> cir) {
		if (!CM.serverConfig.create.sawRecipeCache) return;
		if (ccg$recipes == null) return;
		var level = getLevel();
		if (level == null || ccg$recipeManager != level.getRecipeManager()) return;
		if (ccg$stonecutting != AllConfigs.server().recipes.allowStonecuttingOnSaw.get()) return;
		if (!ItemStack.matches(ccg$input, inventory.getStackInSlot(0))) return;
		if (!ItemStack.matches(ccg$filter, filtering.getFilter())) return;
		cir.setReturnValue(ccg$recipes);
	}
	@Inject(method = "getRecipes", at = @At("RETURN"))
	private void writeCache(CallbackInfoReturnable<List<RecipeHolder<? extends Recipe<?>>>> cir) {
		if (!CM.serverConfig.create.sawRecipeCache) return;
		List<RecipeHolder<? extends Recipe<?>>> recipes = cir.getReturnValue();
		if (recipes instanceof ImmutableList) return;
		var level = getLevel();
		if (level == null) return;
		ccg$recipes = List.copyOf(recipes);
		ccg$input = inventory.getStackInSlot(0).copy();
		ccg$filter = filtering.getFilter().copy();
		ccg$recipeManager = level.getRecipeManager();
		ccg$stonecutting = AllConfigs.server().recipes.allowStonecuttingOnSaw.get();
	}
}
