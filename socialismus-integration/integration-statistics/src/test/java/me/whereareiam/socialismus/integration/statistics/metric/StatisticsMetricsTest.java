package me.whereareiam.socialismus.integration.statistics.metric;

import me.whereareiam.chassis.Extensions;
import me.whereareiam.socialismus.config.ConfigurationTypeResolver;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.integration.statistics.OfficialModules;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.statistica.common.Backend;
import me.whereareiam.statistica.common.ChartNames;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.error.ErrorPolicy;
import me.whereareiam.statistica.metric.MetricSet;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class StatisticsMetricsTest {
	@Test
	void declaresMetricsBothServicesTake() {
		StatisticsMetrics metrics = new StatisticsMetrics(
				mock(ChatContainerService.class),
				mock(ConfigurationTypeResolver.class),
				Set::of,
				new OfficialModules(() -> mock(Extensions.class), id -> Optional.empty()),
				new ChatActivity(mock(EventManager.class))
		);
		BuilderStub statistica = new BuilderStub();

		metrics.declare(statistica);

		assertDoesNotThrow(statistica::build);
	}

	@Test
	void groupsVersionsByWhetherTheyWereReleased() {
		assertEquals(Map.of("release", Map.of("2.0.0", 1)), StatisticsMetrics.version("2.0.0"));
		assertEquals(Map.of("release", Map.of("2.0.0-RC7", 1)), StatisticsMetrics.version("2.0.0-RC7"));
		assertEquals(
				Map.of("dev", Map.of("2.0.0-dev.508+3293b6e", 1)),
				StatisticsMetrics.version("2.0.0-dev.508+3293b6e")
		);
	}

	/** Checks what is declared as every platform's builder does, and sends nothing. */
	private static final class BuilderStub extends StatisticaBuilder<BuilderStub> {
		private BuilderStub() {
			bstatsService(1);
		}

		@Override
		protected @NotNull Backend createBStats(int serviceId, @NotNull MetricSet metrics, @NotNull ChartNames charts) {
			return mock(Backend.class);
		}

		@Override
		protected @NotNull Backend createFastStats(
				@NotNull String token,
				@NotNull MetricSet metrics,
				@NotNull ErrorPolicy errors
		) {
			return mock(Backend.class);
		}
	}
}
