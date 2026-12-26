package me.whereareiam.socialismus.platform.bukkit.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.integration.statistics.StatisticsPlatform;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.platform.bukkit.BukkitStatistica;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class BukkitStatisticsPlatform implements StatisticsPlatform {
	private static final int BSTATS_ID = 19855;

	private final @NotNull Plugin plugin;

	@Override
	public @NotNull StatisticaBuilder<?> builder() {
		return BukkitStatistica.builder(plugin).bstats(BSTATS_ID);
	}

	@Override
	public @NotNull List<ClassLoader> classLoaders() {
		return List.of(getClass().getClassLoader());
	}
}
