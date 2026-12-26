package me.whereareiam.socialismus.module.essentials.feature.lock;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettings;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettingsProvider;

/**
 * Adds the feature to Essentials.
 */
public class LockConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(LockSettingsProvider.class).asEagerSingleton();
		bind(LockSettings.class).toProvider(LockSettingsProvider.class);
		bind(LockMessages.class).toInstance(new GeneratedLockMessages());

		Multibinder.newSetBinder(binder(), Feature.class).addBinding().to(LockFeature.class);
	}
}
