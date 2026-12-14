package io.github.forgestove.create_memoize.foundation.mixin.create;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicReference;
@Mixin(Contraption.class)
public interface ContraptionClientAccessor {
	@Accessor
	AtomicReference<ClientContraption> getClientContraption();
}
