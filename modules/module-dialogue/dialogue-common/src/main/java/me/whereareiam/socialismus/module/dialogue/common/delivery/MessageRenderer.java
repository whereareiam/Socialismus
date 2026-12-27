package me.whereareiam.socialismus.module.dialogue.common.delivery;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.DialogueAlert;
import me.whereareiam.socialismus.module.dialogue.api.model.DialogueFormat;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.config.MessagingFormats;
import me.whereareiam.socialismus.module.dialogue.api.model.config.ModerationFormats;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.unread.Ages;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Shows a private message to its sender, its recipient and the spies, each in the last format of their list in
 * {@code formats/messaging} or {@code formats/moderation} whose conditions the two participants meet.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MessageRenderer {
	private final Provider<MessagingFormats> formats;
	private final Provider<ModerationFormats> moderationFormats;
	private final DialogueConditions conditions;
	private final TextService texts;
	private final Participants participants;
	private final DialogueMessages messages;
	private final Ages ages;

	/**
	 * Shows the sender their message in a {@code sent} format.
	 *
	 * @param message the message, whose sender is on this server
	 */
	public void showSent(@NotNull Message message) {
		show(participants.player(message.getSender()), message, formats.get().getSent());
	}

	/**
	 * Shows the recipient the message in a {@code received} format.
	 *
	 * @param message   the message
	 * @param recipient the recipient, who sees it
	 */
	public void showReceived(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		show(recipient, message, formats.get().getReceived());
	}

	/**
	 * Returns whether a {@code received} format fits a message.
	 *
	 * @param message   the message
	 * @param recipient the recipient, on this server
	 * @return whether the recipient would see it
	 */
	public boolean canShow(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		return select(message, recipient, formats.get().getReceived()) != null;
	}

	/**
	 * Shows the recipient a message that waited, in a {@code received} format followed by its age and without its alert.
	 *
	 * @param message   the message
	 * @param recipient the recipient, who sees it
	 */
	public void showWaiting(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		DialogueFormat format = select(message, recipient, formats.get().getReceived());
		if (format == null) return;

		recipient.send(messages.unread().message(
				texts.value(render(recipient, message, format.getFormat())),
				Value.nested(ages.of(Duration.between(message.getTimestamp(), Instant.now())))
		));
	}

	/**
	 * Shows a spy a message between two other players in a {@code spy} format of {@code formats/moderation}.
	 *
	 * @param message the message
	 * @param spy     the spy, who sees it
	 */
	public void showSpied(@NotNull Message message, @NotNull SocialismusPlayer spy) {
		show(spy, message, moderationFormats.get().getSpy());
	}

	private void show(SocialismusPlayer viewer, Message message, @Nullable List<DialogueFormat> formats) {
		DialogueFormat format = select(message, participants.player(message.getRecipient()), formats);
		if (format == null) {
			Logger.debug("No format matches the private message shown to %s", viewer.getUsername());
			return;
		}

		viewer.sendMessage(render(viewer, message, format.getFormat()));
		if (format.getAlert() != null) alert(viewer, message, format.getAlert());
	}

	private void alert(SocialismusPlayer viewer, Message message, DialogueAlert alert) {
		if (alert.getSound() != null) viewer.playSound(alert.getSound(), 1f, 1f);
		if (alert.getActionBar() != null) viewer.getAudience().sendActionBar(render(viewer, message, alert.getActionBar()));

		DialogueAlert.Title title = alert.getTitle();
		if (title == null) return;

		viewer.getAudience().showTitle(Title.title(
				title.getTitle() == null ? Component.empty() : render(viewer, message, title.getTitle()),
				title.getSubtitle() == null ? Component.empty() : render(viewer, message, title.getSubtitle()),
				Title.Times.times(title.getFadeIn(), title.getStay(), title.getFadeOut())
		));
	}

	/**
	 * Renders a text of a format for its viewer. The message goes in after the text is parsed, so what a player
	 * wrote is never read as the format's own formatting, such as a click that runs a command; the
	 * sender's server read it with the tags of their style.
	 */
	private Component render(SocialismusPlayer viewer, Message message, String text) {
		return texts.word(viewer, Display.chat(Content.of(text))
				.with("senderName", message.getSender().getName())
				.with("recipientName", message.getRecipient().getName())
				.with("message", texts.value(message.getContent())));
	}

	private @Nullable DialogueFormat select(Message message, SocialismusPlayer recipient, @Nullable List<DialogueFormat> formats) {
		if (formats == null) return null;

		SocialismusPlayer sender = participants.player(message.getSender());
		for (DialogueFormat format : formats.reversed())
			if (conditions.of(format).filter(places -> places.fits(sender, recipient)).isPresent())
				return format;

		return null;
	}
}
