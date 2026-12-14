package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(value = CM.ID, type = ConfigType.SERVER)
public class CMServerConfig {
	@Category public Vanilla vanilla = new Vanilla();
	@Category public Create create = new Create();
	public static class Vanilla {
		public boolean ingredientCache = true;
	}
	public static class Create {
		public boolean sawRecipeCache = true;
		public boolean deployerRecipeCache = true;
		public boolean contraptionPoiSyncFix = true;
		public boolean emptyingRecipeCache = true;
		public boolean beltOptimization = true;
		public boolean fanProcessingTimer = true;
		public boolean skipServerParticles = true;
		public boolean factoryGaugeSummaryCache = true;
		public boolean factoryGaugeInactivePanelSkip = true;
	}
}
