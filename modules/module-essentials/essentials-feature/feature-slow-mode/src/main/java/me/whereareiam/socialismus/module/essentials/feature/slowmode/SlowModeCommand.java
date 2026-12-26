package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.essentials.common.feature.ChatCommands;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettings;
import me.whereareiam.socialismus.util.DurationUtil;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * {@code /chat slow <chat> [duration]}: slows a chat down, and without a duration ends the slow mode of a slow chat.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SlowModeCommand {
	private final Provider<SlowModeSettings> settings;
	private final SlowChats slowChats;
	private final SlowModeMessages messages;
	private final ChatCommands chats;

	@Definition("chat-slow")
	@Command("chat slow <chat> [duration]")
	public void slow(
			SocialismusSender sender,
			@Argument(value = "chat", suggestions = "chats") String chat,
			@Nullable @Argument("duration") Duration duration
	) {
		if (!chats.accepts(sender, SlowModeFeature.ID, chat)) return;
		if (duration == null && slowChats.of(chat).isPresent()) {
			slowChats.end(chat);
			sender.send(messages.ended(chat));
			return;
		}

		Duration wait = duration == null ? settings.get().getDuration() : duration;
		if (wait.isNegative() || wait.isZero()) {
			sender.send(messages.notPositive());
			return;
		}

		slowChats.slow(chat, wait);
		sender.send(messages.started(chat, DurationUtil.spoken(wait)));
	}
}
