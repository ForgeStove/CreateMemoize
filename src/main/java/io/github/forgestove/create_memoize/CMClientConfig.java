package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(value = CM.ID, type = ConfigType.CLIENT)
public class CMClientConfig {
	@Category public Create create = new Create();
	public static class Create {
		public boolean contraptionMemoryLeakFix = true;
	}
}
