package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import io.github.forgestove.create_memoize.CM;
import io.github.forgestove.create_memoize.foundation.util.EmptyingRecipeCache;
import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.Optional;
@Mixin(GenericItemEmptying.class)
public abstract class GenericItemEmptyingMixin {
	@WrapMethod(method = "canItemBeEmptied")
	private static boolean cachedCanItemBeEmptied(Level world, ItemStack stack, Operation<Boolean> original) {
		if (!CM.serverConfig.create.emptyingRecipeCache || world.isClientSide) return original.call(world, stack);
		if (PotionFluidHandler.isPotionItem(stack)) return true;
		if (EmptyingRecipeCache.find(world, stack).isPresent()) return true;
		IFluidHandlerItem capability = stack.getCapability(FluidHandler.ITEM);
		if (capability == null) return false;
		for (var i = 0; i < capability.getTanks(); i++)
			if (capability.getFluidInTank(i).getAmount() > 0) return true;
		return false;
	}
	@WrapMethod(method = "emptyItem")
	private static Pair<FluidStack, ItemStack> cachedEmptyItem(
		Level level,
		ItemStack stack,
		boolean simulate,
		Operation<Pair<FluidStack, ItemStack>> original
	) {
		if (!CM.serverConfig.create.emptyingRecipeCache || level.isClientSide) return original.call(level, stack, simulate);
		FluidStack resultingFluid = FluidStack.EMPTY;
		ItemStack resultingItem = ItemStack.EMPTY;
		if (PotionFluidHandler.isPotionItem(stack)) return PotionFluidHandler.emptyPotion(stack, simulate);
		Optional<RecipeHolder<Recipe<SingleRecipeInput>>> recipe = EmptyingRecipeCache.find(level, stack);
		if (recipe.isPresent()) {
			var emptyingRecipe = (EmptyingRecipe) recipe.get().value();
			List<ItemStack> results = emptyingRecipe.rollResults(level.random);
			if (!simulate) stack.shrink(1);
			resultingItem = results.isEmpty() ? ItemStack.EMPTY : results.getFirst();
			resultingFluid = emptyingRecipe.getResultingFluid();
			return Pair.of(resultingFluid, resultingItem);
		}
		ItemStack split = stack.copy();
		split.setCount(1);
		IFluidHandlerItem capability = split.getCapability(FluidHandler.ITEM);
		if (capability == null) return Pair.of(resultingFluid, resultingItem);
		resultingFluid = capability.drain(1000, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
		resultingItem = capability.getContainer().copy();
		if (!simulate) stack.shrink(1);
		return Pair.of(resultingFluid, resultingItem);
	}
}
