package me.whereareiam.socialismus.module.roomster.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.config.defaults.RoomsterSettingsDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;

@Singleton
public class RoomsterSettingsProvider extends ConfigProvider<RoomsterSettings> {
	private final boolean dialogue;

	@Inject
	public RoomsterSettingsProvider(
			@Named("workingPath") Path workingPath,
			@Named("dialogue") boolean dialogue,
			Registry<Reloadable> reloadableRegistry
	) {
		super(workingPath, "settings", RoomsterSettings.class, reloadableRegistry);
		this.dialogue = dialogue;
	}

	@Override
	protected Configura configura() {
		if (dialogue) return super.configura().withDefaults(RoomsterSettingsDefaults.WithDialogue.class);

		return super.configura().withDefaults(RoomsterSettingsDefaults.class);
	}
}
