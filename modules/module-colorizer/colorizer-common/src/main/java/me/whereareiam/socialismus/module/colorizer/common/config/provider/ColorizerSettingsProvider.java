package me.whereareiam.socialismus.module.colorizer.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.module.colorizer.common.config.defaults.ColorizerSettingsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class ColorizerSettingsProvider extends ConfigProvider<ColorizerSettings> {
	@Inject
	public ColorizerSettingsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "settings", ColorizerSettings.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(ColorizerSettingsDefaults.class);
	}
}
