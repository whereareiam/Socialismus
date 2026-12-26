package me.whereareiam.socialismus.module.essentials.feature.restrictions.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

/**
 * Reads {@code modules/essentials/features/restrictions}.
 */
@Singleton
public class RestrictionsSettingsProvider extends ConfigProvider<RestrictionsSettings> {
	@Inject
	public RestrictionsSettingsProvider(@Named("featuresPath") Path featuresPath, Registry<Reloadable> reloadables) {
		super(featuresPath, "restrictions", RestrictionsSettings.class, reloadables);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(RestrictionsSettingsDefaults.class);
	}
}
