package io.github.forgestove.create_memoize.foundation.mixin.minecraft;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.forgestove.create_memoize.CM;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Ingredient.Value;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
@Mixin(Ingredient.class)
public abstract class IngredientCacheMixin {
	@Final @Shadow private Value[] values;
	@Shadow private ItemStack[] itemStacks;
	@Shadow private ICustomIngredient customIngredient;
	@Unique private volatile Set<Item> ccg$itemSet;
	@Shadow
	public abstract boolean isCustom();
	@Shadow
	public abstract boolean isEmpty();
	@Shadow
	public abstract ItemStack[] getItems();
	@Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
	private void testWithCache(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (!CM.serverConfig.vanilla.ingredientCache) return;
		if (stack == null || isCustom() || isEmpty()) return;
		cir.setReturnValue(ccg$getItemSet().contains(stack.getItem()));
	}
	@Unique
	private Set<Item> ccg$getItemSet() {
		Set<Item> itemSet = ccg$itemSet;
		if (itemSet != null) return itemSet;
		ItemStack[] items = getItems();
		itemSet = new ObjectOpenHashSet<>(items.length);
		for (ItemStack item : items) itemSet.add(item.getItem());
		ccg$itemSet = itemSet;
		return itemSet;
	}
	@WrapMethod(method = "getItems")
	private ItemStack[] collectItems(Operation<ItemStack[]> original) {
		if (!CM.serverConfig.vanilla.ingredientCache) return original.call();
		var cached = itemStacks;
		if (cached != null) return cached;
		var items = ItemStackLinkedSet.createTypeAndComponentsSet();
		if (customIngredient != null) {
			var iterator = customIngredient.getItems().iterator();
			while (iterator.hasNext()) items.add(iterator.next());
		} else for (var value : values)
			items.addAll(value.getItems());
		return itemStacks = items.toArray(ItemStack[]::new);
	}
}
