package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_memoize.CM;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
@Mixin({CrushingWheelControllerBlockEntity.class, SawBlockEntity.class})
public abstract class SkipParticleMixin extends SmartBlockEntity {
	public SkipParticleMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@WrapMethod(method = "spawnParticles")
	private void skipServerParticles(ItemStack stack, Operation<Void> original) {
		if (CM.serverConfig.kinetics.skipServerParticles && level != null && !level.isClientSide) return;
		original.call(stack);
	}
}
