package io.github.forgestove.create_memoize.foundation.mixin.minecraft;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import io.github.forgestove.create_memoize.CM;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
@Mixin(Ingredient.class)
public abstract class IngredientCacheMixin {
	@Unique private volatile Entry<ItemStack[], Set<Item>> cm$itemSet;
	@ModifyExpressionValue(
		method = "test(Lnet/minecraft/world/item/ItemStack;)Z",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Ingredient;getItems()[Lnet/minecraft/world/item/ItemStack;")
	)
	private ItemStack[] testWithCache(ItemStack[] items, ItemStack stack, @Cancellable CallbackInfoReturnable<Boolean> cir) {
		var cached = cm$itemSet;
		if (!CM.serverConfig.recipes.ingredientCache || items.length < 8) {
			if (cached != null) cm$itemSet = null;
			return items;
		}
		if (cached == null || cached.getKey() != items) {
			Set<Item> itemSet = new ObjectOpenHashSet<>(items.length);
			for (ItemStack item : items) itemSet.add(item.getItem());
			cm$itemSet = cached = Map.entry(items, itemSet);
		}
		cir.setReturnValue(cached.getValue().contains(stack.getItem()));
		return items;
	}
}
