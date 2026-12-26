package me.whereareiam.socialismus.module.essentials.common.feature;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.api.feature.Features;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsSettings;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runs the features their files turn on: from when Essentials is enabled, and as the files say after every reload.
 */
@Singleton
public final class DefaultFeatures implements Features, EventListener {
	private final List<Feature> features;
	private final Provider<EssentialsSettings> settings;
	private final Set<String> running = ConcurrentHashMap.newKeySet();

	@Inject
	public DefaultFeatures(@NotNull Set<Feature> features, @NotNull Provider<EssentialsSettings> settings) {
		this.features = features.stream().sorted(Comparator.comparing(Feature::getId)).toList();
		this.settings = settings;
	}

	@Override
	public @NotNull List<Feature> all() {
		return features;
	}

	@Override
	public boolean isRunning(@NotNull String id) {
		return running.contains(id);
	}

	/**
	 * Starts every feature its file turns on.
	 *
	 * @throws RuntimeException when one cannot start; those started before are stopped, so Essentials does not run
	 *                          without a feature an administrator counts on
	 */
	public synchronized void start() {
		try {
			features.stream().filter(Feature::isEnabled).forEach(this::start);
		} catch (RuntimeException failure) {
			stop();
			throw failure;
		}
	}

	/**
	 * Stops every feature that runs.
	 */
	public synchronized void stop() {
		features.stream().filter(feature -> isRunning(feature.getId())).forEach(this::stop);
	}

	@SocialisticEvent
	public synchronized void onReloaded(PluginReloadedEvent event) {
		for (Feature feature : features) {
			try {
				follow(feature);
			} catch (RuntimeException failure) {
				Logger.severe(
						"Essentials' feature %s stays %s: %s",
						feature.getId(),
						isRunning(feature.getId()) ? "as it was" : "off",
						failure.getMessage()
				);
			}
		}
	}

	private void follow(Feature feature) {
		boolean runs = isRunning(feature.getId());
		if (runs && feature.isEnabled()) feature.reload();
		if (runs && !feature.isEnabled()) stop(feature);
		if (!runs && feature.isEnabled()) start(feature);
	}

	private void start(Feature feature) {
		feature.start();
		running.add(feature.getId());
		announce("Feature enabled: %s", feature);
	}

	private void stop(Feature feature) {
		running.remove(feature.getId());
		feature.stop();
		announce("Feature disabled: %s", feature);
	}

	private void announce(String text, Feature feature) {
		if (settings.get().getAnnounce().isFeatureInitialization()) Logger.info(text, feature.getId());
	}
}
