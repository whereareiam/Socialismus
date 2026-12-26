package me.whereareiam.socialismus.module.colorizer.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.common.config.defaults.ColorizerCommandsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class ColorizerCommandsProvider extends ConfigProvider<ColorizerCommands> {
	@Inject
	public ColorizerCommandsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "commands", ColorizerCommands.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(ColorizerCommandsDefaults.class);
	}
}
