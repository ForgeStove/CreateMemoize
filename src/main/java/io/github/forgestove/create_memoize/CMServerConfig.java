package io.github.forgestove.create_memoize;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(id = CM.ID, type = ConfigType.SERVER)
public class CMServerConfig {
	@Category public Recipes recipes = new Recipes();
	@Category public Kinetics kinetics = new Kinetics();
	@Category public Logistics logistics = new Logistics();
	@Category public Contraptions contraptions = new Contraptions();
	public static class Recipes {
		public boolean ingredientCache = true;
		public boolean sawRecipeCache = true;
		public boolean deployerRecipeCache = true;
		public boolean emptyingRecipeCache = true;
	}
	public static class Kinetics {
		public boolean beltOptimization = true;
		public boolean fanProcessingTimer = true;
		public boolean skipServerParticles = true;
	}
	public static class Logistics {
		public boolean factoryGaugeSummaryCache = true;
		public boolean factoryGaugeInactivePanelSkip = true;
	}
	public static class Contraptions {
		public boolean contraptionPoiSyncFix = true;
	}
}
