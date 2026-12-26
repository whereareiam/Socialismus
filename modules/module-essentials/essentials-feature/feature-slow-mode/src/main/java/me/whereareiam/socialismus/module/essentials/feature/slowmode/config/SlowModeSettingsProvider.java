package me.whereareiam.socialismus.module.essentials.feature.slowmode.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

/**
 * Reads {@code modules/essentials/features/slow-mode}.
 */
@Singleton
public class SlowModeSettingsProvider extends ConfigProvider<SlowModeSettings> {
	@Inject
	public SlowModeSettingsProvider(@Named("featuresPath") Path featuresPath, Registry<Reloadable> reloadables) {
		super(featuresPath, "slow-mode", SlowModeSettings.class, reloadables);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(SlowModeSettingsDefaults.class);
	}
}
