package me.whereareiam.socialismus.module.warden.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.conditia.model.Node;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;

import java.time.Duration;
import java.util.List;

@Singleton
public class WardenSettingsDefaults implements DefaultsProvider<WardenSettings> {
	@Override
	public WardenSettings supply(WardenSettings settings) {
		settings.setNoticePause(Duration.ofSeconds(10));
		settings.setCensor("***");
		settings.setForgetAfter(Duration.ofDays(30));
		settings.setBypass(permission("socialismus.warden.bypass"));
		settings.setStaff(permission("socialismus.warden.staff"));

		return settings;
	}

	private static Requirements permission(String permission) {
		return Requirements.of(new Node.Sequence(List.of(Node.Mapping.of("permission", new Node.Scalar(permission)))));
	}
}
