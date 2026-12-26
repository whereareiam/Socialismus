package me.whereareiam.socialismus.module.essentials.common.playtime;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.essentials.api.playtime.PlaytimeSource;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * The playtime of a proxy, which has no statistic of its own: what Essentials counted there before.
 */
@RequiredArgsConstructor
public final class CountedPlaytime implements PlaytimeSource {
	private final Stores stores;
	private final String server;

	@Override
	public @NotNull Optional<Duration> played(@NotNull UUID player) {
		return stores.of(PlaytimeStores.SHARES).get(NetworkPlaytime.key(player, server)).or(() -> Optional.of(Duration.ZERO));
	}
}
