package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(id = CM.ID, type = ConfigType.CLIENT)
public class CMClientConfig {
	@Category public Contraptions contraptions = new Contraptions();
	public static class Contraptions {
		public boolean contraptionMemoryLeakFix = true;
	}
}
