package me.whereareiam.socialismus.module.roomster.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.module.roomster.common.config.defaults.RoomsChatDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class RoomsChatProvider extends ConfigProvider<RoomsChatConfig> {
	@Inject
	public RoomsChatProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> reloadableRegistry) {
		super(workingPath, "chat", RoomsChatConfig.class, reloadableRegistry);
	}

	@Override
	protected Configura configura() {
		return super.configura().withDefaults(RoomsChatDefaults.class);
	}
}
