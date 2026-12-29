package me.whereareiam.socialismus.common.chat.worker.base;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.common.chat.spy.Unreached;
import me.whereareiam.socialismus.common.chat.toggle.ChatToggles;
import me.whereareiam.socialismus.event.chat.ChatHeldBackEvent;
import me.whereareiam.socialismus.event.chat.recipient.RecipientsSelectedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.ChatPlaces;
import me.whereareiam.socialismus.service.chat.ChatToggleConditions;
import me.whereareiam.socialismus.util.EventUtil;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the players a message reaches: those its chat's {@code reaches} lets through and who did not turn the chat
 * off. A message that reaches nobody but its sender is kept back when the chat's {@code nobody}, or else
 * {@code notifications.nobody}, is on, and the sender is told why, unless a listener of {@link ChatHeldBackEvent} lets it go out to them.
 */
@Singleton
public class RecipientSelector {
	private final ChatConditions chatConditions;
	private final ChatToggleConditions toggleConditions;
	private final Provider<ChatSettings> settingsProvider;
	private final ChatToggles toggles;
	private final NobodyNotice nobody;

	@Inject
	public RecipientSelector(
			WorkerProcessor<ChatMessage> workerProcessor,
			ChatConditions chatConditions,
			ChatToggleConditions toggleConditions,
			Provider<ChatSettings> settings,
			ChatToggles toggles,
			NobodyNotice nobody
	) {
		this.chatConditions = chatConditions;
		this.toggleConditions = toggleConditions;
		this.settingsProvider = settings;
		this.toggles = toggles;
		this.nobody = nobody;

		workerProcessor.addWorker(new Worker<>(this::selectRecipients, 100, true, false));
	}

	private ChatMessage selectRecipients(ChatMessage chatMessage) {
		if (chatMessage.getChat() == null) {
			chatMessage.setCancelled(true);
			return chatMessage;
		}

		Chat chat = chatMessage.getChat();
		SocialismusPlayer sender = chatMessage.getSender();
		if (chatMessage.isSenderOnly()) {
			chatMessage.setRecipients(new HashSet<>(Set.of(sender)));
			return chatMessage;
		}

		ChatSettings settings = settingsProvider.get();
		int beforeCount = chatMessage.getRecipients().size();

		Map<SocialismusPlayer, Verdict.Failed> refusals = new LinkedHashMap<>();
		Set<SocialismusPlayer> recipients = chatConditions.of(chat)
				.map(places -> reached(places, chatMessage, refusals, reachesPlayersWhoTurnedItOff(chat, sender, settings)))
				.orElseGet(HashSet::new);
		if (!refusals.isEmpty()) chatMessage.setAttribute(Unreached.ATTRIBUTE, new Unreached(Set.copyOf(refusals.keySet())));

		RecipientsSelectedEvent event = new RecipientsSelectedEvent(chatMessage, recipients, chatMessage.isCancelled());
		EventUtil.callEvent(event, () -> chatMessage.setRecipients(event.getNewRecipients()));

		Collection<SocialismusPlayer> finalRecipients = event.getNewRecipients();
		Logger.debug("Recipients before: " + beforeCount + ", after: " + finalRecipients.size());

		if (finalRecipients.isEmpty()) {
			chatMessage.setCancelled(true);
			return chatMessage;
		}

		boolean reachesOthers = finalRecipients.stream().anyMatch(recipient -> recipient != sender);
		if (reachesOthers || !isNobodyNoticed(chat, settings)) return chatMessage;

		holdBack(chatMessage, List.copyOf(refusals.values()));

		return chatMessage;
	}

	private boolean isNobodyNoticed(Chat chat, ChatSettings settings) {
		Boolean own = chat.getParameters().getNobody();

		return own != null ? own : settings.getNotifications().isNobody();
	}

	// A message of a player hosted elsewhere that reaches nobody here is simply not shown here.
	private void holdBack(ChatMessage message, List<Verdict.Failed> refusals) {
		if (!message.getSender().isHostedHere()) {
			message.setCancelled(true);
			return;
		}

		EventUtil.callEvent(new ChatHeldBackEvent(message), () -> {
			nobody.tell(message.getSender(), message.getChat(), refusals);
			message.setCancelled(true);
		});
	}

	private Set<SocialismusPlayer> reached(ChatPlaces places, ChatMessage message, Map<SocialismusPlayer, Verdict.Failed> refusals, boolean reachesToggledOff) {
		Set<SocialismusPlayer> reached = new HashSet<>();
		for (SocialismusPlayer recipient : message.getRecipients()) {
			if (!reachesToggledOff && turnedOff(recipient, message)) continue;

			Verdict verdict = places.reaches(recipient, message);
			if (verdict instanceof Verdict.Failed failed) refusals.put(recipient, failed);
			if (verdict.passed()) reached.add(recipient);
		}

		return reached;
	}

	private boolean turnedOff(SocialismusPlayer recipient, ChatMessage message) {
		return recipient != message.getSender() && toggles.isOff(recipient.getUniqueId(), message.getChat().getId());
	}

	/**
	 * Returns whether a message reaches the players who turned its chat off: when players may not turn chats off,
	 * when this chat may not be turned off, or when the sender meets {@code toggle.bypass}.
	 */
	private boolean reachesPlayersWhoTurnedItOff(Chat chat, SocialismusPlayer sender, ChatSettings settings) {
		ChatSettings.Toggle toggle = settings.getToggle();
		if (toggle == null || !toggle.isEnabled() || !chat.getParameters().isToggleable()) return true;

		return toggleConditions.bypasses(sender);
	}
}
