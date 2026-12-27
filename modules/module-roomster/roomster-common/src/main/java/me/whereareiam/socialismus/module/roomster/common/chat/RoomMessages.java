package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.event.chat.recipient.RecipientsSelectedEvent;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.room.RoomActivity;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;
import me.whereareiam.socialismus.service.spy.SpyTopic;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Puts messages of the rooms chat into the room their sender writes to, and leaves out those who muted it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomMessages implements EventListener {
	/**
	 * After the chat of a message is chosen and before its recipients are.
	 */
	private static final int PRIORITY = 60;

	private final RoomsChat chat;
	private final RoomDirectory directory;
	private final RoomRights rights;
	private final Preferences preferences;
	private final RoomActivity activity;
	private final RoomsterMessages messages;
	private final CommandLines commands;
	private final Provider<RoomsterSettings> settings;

	/**
	 * Returns the step of Socialismus's chat this is.
	 *
	 * @return the worker, to be added and removed
	 */
	public @NotNull Worker<ChatMessage> worker() {
		return new Worker<>(this::enter, PRIORITY, true, false);
	}

	@SocialisticEvent
	public void onRecipients(RecipientsSelectedEvent event) {
		ChatMessage message = event.getChatMessage();
		if (!chat.holds(message)) return;

		message.getAttribute(RoomReference.ATTRIBUTE).ifPresent(room -> event.getNewRecipients().removeIf(recipient ->
				!isSender(message, recipient) && preferences.isMuted(recipient.getUniqueId(), room.room())));
	}

	@SocialisticEvent
	public void onDelivered(ChatDeliveredEvent event) {
		RoomsterSettings.Sound sound = settings.get().getSound();
		if (!sound.isEnabled() || !chat.holds(event.getChatMessage())) return;

		event.getChatMessage().getRecipients().stream()
				.filter(recipient -> !isSender(event.getChatMessage(), recipient))
				.forEach(recipient -> recipient.playSound(sound.getKey(), sound.getVolume(), sound.getPitch()));
	}

	ChatMessage enter(ChatMessage message) {
		// What another server sent was checked there, and carries its room.
		if (message.isCancelled() || !chat.holds(message) || !message.getSender().isHostedHere()) return message;

		SocialismusPlayer sender = message.getSender();
		Optional<Room> room = message.getAttribute(RoomReference.ATTRIBUTE)
				.flatMap(reference -> directory.find(reference.room()))
				.or(() -> preferences.current(sender.getUniqueId()));
		if (room.isEmpty()) return refuse(message, messages.rooms().none(commands.line(RoomsterCommands.LIST)));
		if (!mayWrite(sender, room.get())) return refuse(message, messages.writing().refused(room.get().getName()));

		message.setAttribute(RoomReference.ATTRIBUTE, RoomReference.to(room.get()));
		message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of(SpiedRooms.ID, room.get().getName()));
		message.setConfidential(room.get().getVisibility() == RoomVisibility.PRIVATE);
		activity.touch(room.get().getId());

		return message;
	}

	private boolean mayWrite(SocialismusPlayer player, Room room) {
		return directory.member(room.getId(), player.getUniqueId())
				.filter(member -> rights.holds(member, RoomRight.WRITE))
				.isPresent();
	}

	private static boolean isSender(ChatMessage message, SocialismusPlayer player) {
		return player.getUniqueId().equals(message.getSender().getUniqueId());
	}

	private static ChatMessage refuse(ChatMessage message, Message why) {
		message.getSender().send(why);
		message.setCancelled(true);

		return message;
	}
}
