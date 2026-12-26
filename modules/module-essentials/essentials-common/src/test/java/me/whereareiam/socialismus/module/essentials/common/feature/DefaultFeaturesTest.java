package me.whereareiam.socialismus.module.essentials.common.feature;

import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsSettings;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class DefaultFeaturesTest {
	private final Recorded lock = new Recorded("lock");
	private final Recorded slow = new Recorded("slow-mode");
	private DefaultFeatures features;

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		EssentialsSettings settings = new EssentialsSettings();
		settings.setAnnounce(new EssentialsSettings.Announce());
		features = new DefaultFeatures(Set.of(slow, lock), () -> settings);
	}

	@Test
	void startsOnlyWhatIsTurnedOn_AndListsBoth() {
		slow.enabled = false;

		features.start();

		assertEquals(List.of(lock, slow), features.all());
		assertTrue(features.isRunning("lock"));
		assertFalse(features.isRunning("slow-mode"));
	}

	@Test
	void aReloadStartsStopsAndRefreshes() {
		slow.enabled = false;
		features.start();
		features.onReloaded(new PluginReloadedEvent());
		lock.enabled = false;
		slow.enabled = true;

		features.onReloaded(new PluginReloadedEvent());

		assertEquals(List.of("start", "reload", "stop"), lock.calls);
		assertEquals(List.of("start"), slow.calls);
		assertFalse(features.isRunning("lock"));
		assertTrue(features.isRunning("slow-mode"));
	}

	@Test
	void aFeatureWhoseFileCannotBeUsedStopsTheStart_ButNotAReload() {
		slow.failing = true;

		assertThrows(IllegalStateException.class, features::start);
		assertFalse(features.isRunning("lock"));

		features.onReloaded(new PluginReloadedEvent());
		assertTrue(features.isRunning("lock"));
		assertFalse(features.isRunning("slow-mode"));
	}

	private static final class Recorded implements Feature {
		private final String id;
		private final List<String> calls = new ArrayList<>();
		private boolean enabled = true;
		private boolean failing;

		private Recorded(String id) {
			this.id = id;
		}

		public @NotNull String getId() {
			return id;
		}

		public boolean isEnabled() {
			return enabled;
		}

		public void start() {
			if (failing) throw new IllegalStateException("broken file");
			calls.add("start");
		}

		public void reload() {
			calls.add("reload");
		}

		public void stop() {
			calls.add("stop");
		}
	}
}
