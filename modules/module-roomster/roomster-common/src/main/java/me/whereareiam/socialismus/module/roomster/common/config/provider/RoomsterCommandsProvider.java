package me.whereareiam.socialismus.module.roomster.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.common.config.defaults.RoomsterCommandsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class RoomsterCommandsProvider extends ConfigProvider<RoomsterCommands> {
	@Inject
	public RoomsterCommandsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "commands", RoomsterCommands.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(RoomsterCommandsDefaults.class);
	}
}
