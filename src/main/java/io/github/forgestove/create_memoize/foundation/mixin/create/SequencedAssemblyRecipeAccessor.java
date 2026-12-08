package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(SequencedAssemblyRecipe.class)
public interface SequencedAssemblyRecipeAccessor {
	@Invoker
	boolean callAppliesTo(ResourceLocation id, ItemStack input);
	@Invoker
	SequencedRecipe<?> callGetNextRecipe(ItemStack input);
	@Invoker
	ItemStack callAdvance(ResourceLocation id, ItemStack input, RandomSource random);
}
