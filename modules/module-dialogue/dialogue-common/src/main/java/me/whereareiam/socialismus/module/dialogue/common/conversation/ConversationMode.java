package me.whereareiam.socialismus.module.dialogue.common.conversation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.chat.focus.FocusTarget;
import me.whereareiam.socialismus.util.ComponentUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Conversation mode: what a player writes in chat goes to their partner as private messages.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ConversationMode {
	private static final String MODULE = "dialogue";

	private final ChatFocus focus;
	private final DialogueMessages messages;

	/**
	 * Returns the partner of a player in conversation mode.
	 */
	public @NotNull Optional<Participant> partnerOf(@NotNull SocialismusPlayer player) {
		return focus.current(player)
				.filter(Partner.class::isInstance)
				.map(target -> ((Partner) target).participant());
	}

	/**
	 * Puts a player in conversation mode, in place of whatever their chat was switched to.
	 *
	 * @param player  the player
	 * @param partner who they write to
	 * @param sending sends a text of theirs to the partner
	 */
	public void enter(@NotNull SocialismusPlayer player, @NotNull Participant partner, @NotNull Consumer<String> sending) {
		focus.enter(player, new Partner(partner, sending, messages.messaging().conversationMode()));
	}

	/**
	 * Takes a player out of conversation mode.
	 */
	public void leave(@NotNull SocialismusPlayer player) {
		if (partnerOf(player).isPresent()) focus.leave(player);
	}

	/**
	 * Takes every player out of conversation mode.
	 */
	public void close() {
		focus.close(MODULE);
	}

	private record Partner(Participant participant, Consumer<String> sending, DialogueMessages.ConversationMode texts) implements FocusTarget {
		@Override
		public @NotNull String module() {
			return MODULE;
		}

		@Override
		public @NotNull Message entered() {
			return texts.entered(participant.getName());
		}

		@Override
		public @NotNull Message left() {
			return texts.left(participant.getName());
		}

		@Override
		public boolean take(@NotNull ChatMessage message) {
			sending.accept(ComponentUtil.toPlain(message.getContent()));

			return false;
		}
	}
}
