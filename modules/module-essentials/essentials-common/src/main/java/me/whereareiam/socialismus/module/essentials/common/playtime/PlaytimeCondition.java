package me.whereareiam.socialismus.module.essentials.common.playtime;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.conditia.result.Reason;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.api.playtime.Playtime;
import me.whereareiam.socialismus.util.DurationUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * {@code essentials:playtime: 30m}: holds when the player has played that long, on all servers together or, with
 * {@code on: server}, on this one.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PlaytimeCondition implements ConditionType.Single<SocialismusPlayer, PlaytimeCondition.Settings> {
	private final Playtime playtime;

	@Override
	public @NotNull String name() {
		return "playtime";
	}

	@Override
	public @NotNull Class<SocialismusPlayer> subject() {
		return SocialismusPlayer.class;
	}

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Optional<String> main() {
		return Optional.of("duration");
	}

	@Override
	public @NotNull Set<Class<? extends Reason>> reasons() {
		return Set.of(Missing.class, Reached.class);
	}

	@Override
	public @NotNull Outcome holds(@NotNull SocialismusPlayer player, @NotNull Settings settings) {
		UUID id = player.getUniqueId();
		Duration played = settings.on() == Scope.SERVER ? playtime.here(id) : playtime.everywhere(id);
		Duration remaining = settings.duration().minus(played);
		if (remaining.isNegative() || remaining.isZero()) return Outcome.pass(new Reached(settings.duration()));

		return Outcome.fail(new Missing(remaining, settings.duration()));
	}

	/**
	 * Where the time counts.
	 */
	public enum Scope {
		/** On all servers that share it. */
		NETWORK,
		/** On this server only. */
		SERVER
	}

	/**
	 * The condition's settings.
	 *
	 * @param duration how long the player must have played
	 * @param on       where; everywhere when left out
	 */
	public record Settings(@NotNull Duration duration, @Nullable Scope on) {
		public Settings {
			if (duration == null) throw new IllegalArgumentException("a playtime needs a duration");
			if (duration.isNegative() || duration.isZero())
				throw new IllegalArgumentException("a playtime is a positive time, not " + duration);
			on = on == null ? Scope.NETWORK : on;
		}
	}

	/**
	 * The player has not played long enough: {@code essentials:playtime.missing}.
	 *
	 * @param remaining how long they still have to play
	 * @param required  how long it takes
	 */
	public record Missing(@NotNull Duration remaining, @NotNull Duration required) implements Reason {
		@Override
		public @NotNull Map<String, String> values() {
			return Map.of("remaining", DurationUtil.spoken(remaining), "required", DurationUtil.spoken(required));
		}
	}

	/**
	 * The player has played too long for a list that asks for {@code not}: {@code essentials:playtime.reached}.
	 *
	 * @param required how long it takes
	 */
	public record Reached(@NotNull Duration required) implements Reason {
		@Override
		public @NotNull Map<String, String> values() {
			return Map.of("required", DurationUtil.spoken(required));
		}
	}
}
