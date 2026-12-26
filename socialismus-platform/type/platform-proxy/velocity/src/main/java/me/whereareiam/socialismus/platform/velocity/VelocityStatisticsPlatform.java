package me.whereareiam.socialismus.platform.velocity;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.integration.statistics.StatisticsPlatform;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.platform.velocity.VelocityStatistica;
import org.bstats.velocity.Metrics;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * Takes bStats' factory from Socialismus's injector: Velocity's cannot make it, because the jar relocates Guice, and
 * with it the annotations of the factory's constructor.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class VelocityStatisticsPlatform implements StatisticsPlatform {
	private static final int BSTATS_ID = 22720;

	private final @NotNull VelocitySocialismus plugin;
	private final @NotNull ProxyServer server;
	private final @NotNull Logger logger;
	private final @NotNull Path dataPath;
	private final @NotNull Metrics.Factory bstats;

	@Override
	public @NotNull StatisticaBuilder<?> builder() {
		return VelocityStatistica.builder(plugin, server, logger, dataPath).bstats(bstats, BSTATS_ID);
	}
}
