package me.whereareiam.socialismus.module.essentials.platform.neoforge;

import me.whereareiam.socialismus.module.essentials.api.playtime.PlaytimeSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads the game's own playtime statistic on NeoForge, so it includes the time before Essentials was installed.
 * <p>
 * The class of a statistic's id was renamed after Minecraft 1.21.1. The statistic is found by the text of its id and
 * that class is never named, so this one class runs on every version.
 */
public final class NeoForgePlaytime implements PlaytimeSource {
	private static final String PLAYTIME = "minecraft:play_time";
	private static final int MILLIS_PER_TICK = 50;

	@Override
	public @NotNull Optional<Duration> played(@NotNull UUID player) {
		return Optional.ofNullable(ServerLifecycleHooks.getCurrentServer())
				.map(server -> server.getPlayerList().getPlayer(player))
				.map(NeoForgePlaytime::played);
	}

	private static Duration played(ServerPlayer player) {
		for (Stat<?> statistic : Stats.CUSTOM)
			if (statistic.getValue().toString().equals(PLAYTIME))
				return Duration.ofMillis((long) player.getStats().getValue(statistic) * MILLIS_PER_TICK);

		throw new IllegalStateException("The game has no statistic " + PLAYTIME);
	}
}
