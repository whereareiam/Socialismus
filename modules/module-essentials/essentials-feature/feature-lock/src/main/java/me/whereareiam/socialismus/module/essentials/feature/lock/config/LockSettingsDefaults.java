package me.whereareiam.socialismus.module.essentials.feature.lock.config;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.condition.ConditionLists;

@Singleton
public class LockSettingsDefaults implements DefaultsProvider<LockSettings> {
	@Override
	public LockSettings supply(LockSettings settings) {
		settings.setEnabled(true);
		settings.setBypass(ConditionLists.permission("socialismus.essentials.lock.bypass"));

		return settings;
	}
}
