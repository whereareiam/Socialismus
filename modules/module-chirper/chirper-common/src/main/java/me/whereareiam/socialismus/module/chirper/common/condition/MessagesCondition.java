package me.whereareiam.socialismus.module.chirper.common.condition;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * {@code chirper:messages: 15}: holds when the player read that many chat messages since the last announcement Chirper
 * sent them, so that a quiet chat is not filled with announcements.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class MessagesCondition implements ConditionType.Single<SocialismusPlayer, MessagesCondition.Settings> {
	private final ReadMessages messages;

	@Override
	public @NotNull String name() {
		return "messages";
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
		return Optional.of("count");
	}

	@Override
	public @NotNull Outcome holds(@NotNull SocialismusPlayer player, @NotNull Settings settings) {
		return Outcome.when(messages.of(player) >= settings.count());
	}

	/**
	 * The condition's settings.
	 *
	 * @param count how many messages the player must have read
	 */
	public record Settings(int count) {
		public Settings {
			if (count <= 0) throw new IllegalArgumentException("messages needs a number above 0, not " + count);
		}
	}
}
