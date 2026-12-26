package me.whereareiam.socialismus.integration.statistics;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;

/**
 * Turns Socialismus's statistics on. Each platform binds its {@link StatisticsPlatform}.
 */
public final class StatisticsConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		Multibinder.newSetBinder(binder(), RuntimeLifecycle.class).addBinding().to(StatisticsLifecycle.class);
	}
}
