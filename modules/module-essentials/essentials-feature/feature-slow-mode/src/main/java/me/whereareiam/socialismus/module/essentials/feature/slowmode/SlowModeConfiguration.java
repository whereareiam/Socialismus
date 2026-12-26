package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettings;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettingsProvider;

/**
 * Adds the feature to Essentials.
 */
public class SlowModeConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(SlowModeSettingsProvider.class).asEagerSingleton();
		bind(SlowModeSettings.class).toProvider(SlowModeSettingsProvider.class);
		bind(SlowModeMessages.class).toInstance(new GeneratedSlowModeMessages());

		Multibinder.newSetBinder(binder(), Feature.class).addBinding().to(SlowModeFeature.class);
	}
}
