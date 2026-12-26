package me.whereareiam.socialismus.module.essentials.feature.slowmode.config;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.condition.ConditionLists;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class SlowModeSettingsDefaults implements DefaultsProvider<SlowModeSettings> {
	@Override
	public SlowModeSettings supply(SlowModeSettings settings) {
		settings.setEnabled(true);
		settings.setDuration(Duration.ofSeconds(10));
		settings.setDurations(new ArrayList<>(List.of(new SlowModeSettings.Other(
				Duration.ofSeconds(3),
				ConditionLists.permission("socialismus.essentials.slow-mode.vip")
		))));
		settings.setBypass(ConditionLists.permission("socialismus.essentials.slow-mode.bypass"));

		return settings;
	}
}
