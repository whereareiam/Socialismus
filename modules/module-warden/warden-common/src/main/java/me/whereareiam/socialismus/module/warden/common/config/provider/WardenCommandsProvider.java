package me.whereareiam.socialismus.module.warden.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;
import me.whereareiam.socialismus.module.warden.common.config.defaults.WardenCommandsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class WardenCommandsProvider extends ConfigProvider<WardenCommands> {
	@Inject
	public WardenCommandsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "commands", WardenCommands.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(WardenCommandsDefaults.class);
	}
}
