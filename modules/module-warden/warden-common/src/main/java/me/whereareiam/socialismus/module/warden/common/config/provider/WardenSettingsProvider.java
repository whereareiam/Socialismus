package me.whereareiam.socialismus.module.warden.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.common.config.defaults.WardenSettingsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class WardenSettingsProvider extends ConfigProvider<WardenSettings> {
	@Inject
	public WardenSettingsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "settings", WardenSettings.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(WardenSettingsDefaults.class);
	}
}
