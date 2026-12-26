package me.whereareiam.socialismus.module.chatter.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.ChatterSettingsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class ChatterSettingsProvider extends ConfigProvider<ChatterSettings> {
	@Inject
	public ChatterSettingsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "settings", ChatterSettings.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(ChatterSettingsDefaults.class);
	}
}
