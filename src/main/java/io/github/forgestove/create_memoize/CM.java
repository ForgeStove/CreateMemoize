package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.registration.ConfigHandler;
import net.neoforged.fml.common.Mod;
@Mod(CM.ID)
public class CM {
	public static final String ID = "create_memoize";
	public static final CMServerConfig serverConfig = ConfigHandler.builder(CMServerConfig.class).build().getConfig();
	public static final CMClientConfig clientConfig = ConfigHandler.builder(CMClientConfig.class).build().getConfig();
}
