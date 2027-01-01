package aether.client.mixin;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Sets an option without the range check, which Fullbright needs. */
@Mixin(OptionInstance.class)
public interface OptionMixin {
	@Accessor("value")
	void aether$setValue(Object value);
}
