package me.whereareiam.socialismus.common.chat.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.common.chat.processor.FormattedChatMessageProcessor;
import me.whereareiam.socialismus.common.text.SpyMessages;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.service.spy.SpyTopic;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Shows the staff who watch the chat messages that did not reach them, once each and marked. The sender's server
 * decides whether a message is hidden from them, and says so in its {@link SpyTopic}.
 */
@Singleton
public class ChatSpying implements EventListener {
	private final Spying spying;
	private final ChatRenderService renderer;
	private final FormattedChatMessageProcessor formats;
	private final TextService texts;
	private final SpyMessages messages;

	@Inject
	public ChatSpying(
			@NotNull Spying spying,
			@NotNull ChatRenderService renderer,
			@NotNull FormattedChatMessageProcessor formats,
			@NotNull TextService texts,
			@NotNull SpyMessages messages,
			@NotNull EventManager eventManager
	) {
		this.spying = spying;
		this.renderer = renderer;
		this.formats = formats;
		this.texts = texts;
		this.messages = messages;

		eventManager.register(this);
	}

	/**
	 * Decides whether staff may read a message, before it goes to the other servers.
	 */
	@SocialisticEvent
	public void onBroadcast(ChatBroadcastEvent event) {
		ChatMessage message = event.getChatMessage();
		if (message.getChat() == null || !message.getSender().isHostedHere()) return;

		SpyTopic topic = message.getAttribute(SpyTopic.ATTRIBUTE)
				.orElseGet(() -> SpyTopic.of(ChatSubject.ID, message.getChat().getId()));
		boolean hidden = topic.hidden()
				|| !message.getChat().getParameters().isSpyable()
				|| spying.hides(topic.subject(), message.getSender());
		message.setAttribute(SpyTopic.ATTRIBUTE, topic.hidden(hidden));
	}

	@SocialisticEvent
	public void onDelivered(ChatDeliveredEvent event) {
		FormattedChatMessage message = event.getChatMessage();
		show(message, watching(message));
		tellSender(message);
	}

	/**
	 * Shows a message of another server that reached nobody here to those who watch, and nothing when it was stopped for
	 * another reason.
	 *
	 * @param message the message, as the chat's steps left it
	 */
	public void missed(@NotNull ChatMessage message) {
		if (message.getSender().isHostedHere()) return;

		Collection<SocialismusPlayer> watching = watching(message);
		if (watching.isEmpty()) return;

		message.setCancelled(false);
		show(message instanceof FormattedChatMessage formatted ? formatted : formats.process(message), watching);
		message.setCancelled(true);
	}

	private void show(FormattedChatMessage message, Collection<SocialismusPlayer> watching) {
		if (message.getFormat() == null) return;

		for (SocialismusPlayer staff : watching)
			staff.send(messages.line(texts.value(renderer.render(message, staff))));
	}

	private Collection<SocialismusPlayer> watching(ChatMessage message) {
		Optional<Unreached> unreached = message.getAttribute(Unreached.ATTRIBUTE);
		Optional<SpyTopic> topic = message.getAttribute(SpyTopic.ATTRIBUTE).filter(known -> !known.hidden());
		if (unreached.isEmpty() || topic.isEmpty()) return List.of();

		return spying.watching(topic.get().subject(), List.of(topic.get().detail())).stream()
				.filter(unreached.get().players()::contains)
				.toList();
	}

	// Of a chat that reaches everyone there is nothing to tell.
	private void tellSender(FormattedChatMessage message) {
		Chat chat = message.getChat();
		if (chat == null || !message.getSender().isHostedHere() || !isLimited(chat)) return;

		message.getAttribute(SpyTopic.ATTRIBUTE)
				.filter(topic -> !topic.hidden() && topic.subject().equals(ChatSubject.ID))
				.ifPresent(topic -> spying.notify(ChatSubject.ID, message.getSender(), messages.notice(chat.getId())));
	}

	private static boolean isLimited(Chat chat) {
		return chat.getReaches() != null && !chat.getReaches().getConditions().items().isEmpty();
	}
}
