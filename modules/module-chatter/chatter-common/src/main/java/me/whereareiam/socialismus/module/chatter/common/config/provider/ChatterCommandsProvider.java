package me.whereareiam.socialismus.module.chatter.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.ChatterCommandsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class ChatterCommandsProvider extends ConfigProvider<ChatterCommands> {
	@Inject
	public ChatterCommandsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "commands", ChatterCommands.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(ChatterCommandsDefaults.class);
	}
}
