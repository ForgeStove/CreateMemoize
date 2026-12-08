package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(DeployerBlockEntity.class)
public abstract class DeployerRecipeCacheMixin extends KineticBlockEntity {
	@Shadow ItemStackHandler recipeInv;
	@Unique private RecipeHolder<? extends Recipe<? extends RecipeInput>> ccg$recipe;
	@Unique private ResourceLocation ccg$saId;
	@Unique private ItemStack ccg$input = ItemStack.EMPTY;
	@Unique private ItemStack ccg$held = ItemStack.EMPTY;
	@Unique private RecipeManager ccg$recipeManager;
	@Unique private boolean ccg$recipeCached;
	public DeployerRecipeCacheMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@Shadow
	public abstract DeployerFakePlayer getPlayer();
	@Inject(method = "getRecipe", at = @At("HEAD"), cancellable = true)
	private void readRecipeCache(ItemStack stack, CallbackInfoReturnable<RecipeHolder<? extends Recipe<? extends RecipeInput>>> cir) {
		if (!CM.serverConfig.create.deployerRecipeCache) return;
		if (!ccg$recipeCached) return;
		var level = getLevel();
		if (level == null || ccg$recipeManager != level.getRecipeManager()) return;
		var player = getPlayer();
		if (player == null) return;
		if (!ItemStack.matches(ccg$input, stack)) return;
		if (!ItemStack.matches(ccg$held, player.getMainHandItem())) return;
		if (ccg$saId == null) {
			cir.setReturnValue(ccg$recipe);
			return;
		}
		RecipeHolder<? extends Recipe<? extends RecipeInput>> rebuilt = ccg$rebuildSequenced(stack, player, level);
		if (rebuilt != null) {
			cir.setReturnValue(rebuilt);
			return;
		}
		ccg$recipeCached = false;
		ccg$saId = null;
	}
	@Unique
	private RecipeHolder<? extends Recipe<? extends RecipeInput>> ccg$rebuildSequenced(
		ItemStack input,
		DeployerFakePlayer player,
		Level level
	) {
		var id = ccg$saId;
		var holder = level.getRecipeManager().byKey(id).orElse(null);
		if (holder == null || !(holder.value() instanceof SequencedAssemblyRecipe)) return null;
		var accessor = (SequencedAssemblyRecipeAccessor) holder.value();
		if (!accessor.callAppliesTo(id, input)) return null;
		var next = accessor.callGetNextRecipe(input);
		if (!(next.getRecipe() instanceof DeployerApplicationRecipe deployer)) return null;
		deployer.enforceNextResult(() -> accessor.callAdvance(id, input, level.random));
		if (recipeInv == null) return new RecipeHolder<>(id, deployer);
		recipeInv.setStackInSlot(0, input);
		recipeInv.setStackInSlot(1, player.getMainHandItem());
		if (deployer.matches(new RecipeWrapper(recipeInv), level)) return new RecipeHolder<>(id, deployer);
		return null;
	}
	@Inject(method = "getRecipe", at = @At("RETURN"))
	private void writeRecipeCache(ItemStack stack, CallbackInfoReturnable<RecipeHolder<? extends Recipe<? extends RecipeInput>>> cir) {
		if (!CM.serverConfig.create.deployerRecipeCache) return;
		var level = getLevel();
		var player = getPlayer();
		if (level == null || player == null) {
			ccg$recipeCached = false;
			ccg$saId = null;
			return;
		}
		RecipeHolder<? extends Recipe<? extends RecipeInput>> result = cir.getReturnValue();
		var sequenced = false;
		if (result != null) {
			var parent = level.getRecipeManager().byKey(result.id()).orElse(null);
			sequenced = parent != null && parent.value() instanceof SequencedAssemblyRecipe;
			if (!sequenced && (parent == null || parent.value() != result.value())) {
				ccg$recipeCached = false;
				ccg$saId = null;
				return;
			}
		}
		if (sequenced) {
			ccg$saId = result.id();
			ccg$recipe = null;
		} else {
			ccg$saId = null;
			ccg$recipe = result;
		}
		ccg$input = stack.copy();
		ccg$held = player.getMainHandItem().copy();
		ccg$recipeManager = level.getRecipeManager();
		ccg$recipeCached = true;
	}
}
