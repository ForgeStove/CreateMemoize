package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.registration.ConfigHandler;
import net.neoforged.fml.common.Mod;
@Mod(CM.ID)
public class CM {
	public static final String ID = "create_memoize";
	public static final CMConfig serverConfig = ConfigHandler.builder(CMConfig.class).build().getConfig();
}
