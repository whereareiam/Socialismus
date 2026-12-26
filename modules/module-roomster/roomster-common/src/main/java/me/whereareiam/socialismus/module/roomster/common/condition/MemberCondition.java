package me.whereareiam.socialismus.module.roomster.common.condition;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.model.NoSettings;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;
import org.jetbrains.annotations.NotNull;

/**
 * {@code roomster:member: [recipient, message]}: holds when the player is in the room the message is written in, so the
 * {@code reaches} of the rooms chat shows it to the members alone.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class MemberCondition implements ConditionType.Pair<SocialismusPlayer, ChatMessage, NoSettings> {
	private final RoomDirectory directory;

	@Override
	public @NotNull String name() {
		return "member";
	}

	@Override
	public @NotNull Class<SocialismusPlayer> first() {
		return SocialismusPlayer.class;
	}

	@Override
	public @NotNull Class<ChatMessage> second() {
		return ChatMessage.class;
	}

	@Override
	public @NotNull Class<NoSettings> settings() {
		return NoSettings.class;
	}

	@Override
	public @NotNull Outcome holds(@NotNull SocialismusPlayer player, @NotNull ChatMessage message, @NotNull NoSettings settings) {
		return Outcome.when(message.getAttribute(RoomReference.ATTRIBUTE)
				.filter(reference -> directory.member(reference.room(), player.getUniqueId()).isPresent())
				.isPresent());
	}
}
