package me.whereareiam.socialismus.module.colorizer.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;

import java.util.List;

@Singleton
public class ColorizerSettingsDefaults implements DefaultsProvider<ColorizerSettings> {
	@Override
	public ColorizerSettings supply(ColorizerSettings settings) {
		settings.setPlaces(List.of("*"));
		settings.setExcluded(List.of());

		return settings;
	}
}
