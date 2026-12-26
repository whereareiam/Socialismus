package me.whereareiam.socialismus.module.essentials.feature.restrictions.config;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.condition.ConditionLists;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class RestrictionsSettingsDefaults implements DefaultsProvider<RestrictionsSettings> {
	@Override
	public RestrictionsSettings supply(RestrictionsSettings settings) {
		settings.setEnabled(false);
		settings.setRules(new ArrayList<>(List.of(new RestrictionsSettings.Rule(
				"playtime",
				new ArrayList<>(List.of(RestrictionsSettings.Rule.EVERY_CHAT)),
				true,
				ConditionLists.of("essentials:playtime", "30m")
		))));

		return settings;
	}
}
