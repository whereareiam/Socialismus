package me.whereareiam.socialismus.module.chatter.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;

import java.time.Duration;

@Singleton
public class ChatterSettingsDefaults implements DefaultsProvider<ChatterSettings> {
	@Override
	public ChatterSettings supply(ChatterSettings settings) {
		settings.setDelay(Duration.ofMillis(500));

		return settings;
	}
}
