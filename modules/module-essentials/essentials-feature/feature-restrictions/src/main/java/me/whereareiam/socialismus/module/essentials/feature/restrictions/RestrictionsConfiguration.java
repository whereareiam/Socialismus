package me.whereareiam.socialismus.module.essentials.feature.restrictions;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettings;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettingsProvider;

/**
 * Adds the feature to Essentials.
 */
public class RestrictionsConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(RestrictionsSettingsProvider.class).asEagerSingleton();
		bind(RestrictionsSettings.class).toProvider(RestrictionsSettingsProvider.class);

		Multibinder.newSetBinder(binder(), Feature.class).addBinding().to(RestrictionsFeature.class);
	}
}
