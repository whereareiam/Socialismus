package me.whereareiam.socialismus.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.trigger.CommandChatTrigger;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.condition.WaitingReason;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.ChatCommandService;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.chat.focus.FocusTarget;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hands what a chat's command writes to the chat pipeline with its chat named, so no trigger chooses another one, and
 * switches a player's chat through {@link ChatFocus}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultChatCommandService implements ChatCommandService {
	private static final String MODULE = "socialismus";

	private final ChatContainerService chats;
	private final ChatConditions conditions;
	private final ConditionTexts conditionTexts;
	private final ChatCoordinationService coordination;
	private final ChatFocus focus;
	private final ChatMessages messages;

	@Override
	public void write(@NotNull SocialismusPlayer player, @NotNull String chatId, @NotNull String text) {
		Optional<Commanded> commanded = find(chatId);
		if (commanded.isEmpty()) {
			player.send(messages.toggle().unknown(chatId));
			return;
		}

		coordination.coordinate(message(player, commanded.get(), text));
	}

	@Override
	public void toggle(@NotNull SocialismusPlayer player, @NotNull String chatId) {
		if (isIn(player, chatId)) {
			focus.leave(player);
			return;
		}

		Optional<Commanded> commanded = find(chatId);
		if (commanded.isEmpty()) {
			player.send(messages.toggle().unknown(chatId));
			return;
		}

		Optional<Verdict> verdict = conditions.of(commanded.get().chat()).map(places -> places.writes(message(player, commanded.get(), "")));
		if (verdict.isPresent() && verdict.get() instanceof Verdict.Failed failed && isAboutThePlayer(failed)) {
			conditionTexts.denied(failed, "socialismus.chat", Map.of("chat", chatId))
					.ifPresentOrElse(player::send, () -> player.send(messages.noChatMatch()));
			return;
		}

		focus.enter(player, new ChatTarget(chatId, "/" + commanded.get().trigger().getCommand()));
	}

	private Optional<Commanded> find(String chatId) {
		return chats.getChat(chatId).flatMap(chat -> chat.getTriggers() == null ? Optional.empty() : chat.getTriggers().stream()
				.filter(CommandChatTrigger.class::isInstance)
				.findFirst()
				.map(trigger -> new Commanded(chat, (CommandChatTrigger) trigger)));
	}

	private boolean isIn(SocialismusPlayer player, String chatId) {
		return focus.current(player)
				.filter(ChatTarget.class::isInstance)
				.filter(target -> ((ChatTarget) target).chatId.equals(chatId))
				.isPresent();
	}

	/**
	 * Returns whether a condition refused the player themselves, not what they write or how soon they write again.
	 */
	private static boolean isAboutThePlayer(Verdict.Failed failed) {
		return !failed.parts().contains(ConditionParts.MESSAGE)
				&& failed.reason().filter(WaitingReason.class::isInstance).isEmpty();
	}

	private static ChatMessage message(SocialismusPlayer player, Commanded commanded, String text) {
		return ChatMessage.builder()
				.id(ThreadLocalRandom.current().nextInt())
				.sender(player)
				.recipients(new ArrayList<>())
				.content(Component.text(text))
				.chat(commanded.chat())
				.trigger(commanded.trigger())
				.build();
	}

	/**
	 * A chat and the first of its commands.
	 */
	private record Commanded(InternalChat chat, CommandChatTrigger trigger) {
	}

	/**
	 * A chat a player's chat is switched to, found anew for every message, as a reload replaces it.
	 */
	@RequiredArgsConstructor
	private final class ChatTarget implements FocusTarget {
		private final String chatId;
		private final String command;

		@Override
		public @NotNull String module() {
			return MODULE;
		}

		@Override
		public @NotNull Message entered() {
			return messages.switched().on(chatId, command);
		}

		@Override
		public @NotNull Message left() {
			return messages.switched().off(chatId);
		}

		@Override
		public boolean take(@NotNull ChatMessage message) {
			Optional<Commanded> commanded = find(chatId);
			if (commanded.isEmpty()) {
				focus.leave(message.getSender());
				return false;
			}

			message.setChat(commanded.get().chat());
			message.setTrigger(commanded.get().trigger());

			return true;
		}
	}
}
