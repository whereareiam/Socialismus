package me.whereareiam.socialismus.module.chirper.common.condition;

import com.google.inject.Singleton;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts the chat messages each player read since the last announcement Chirper sent them, or since they joined. A
 * message counts for everyone it reached, its writer included, unless it reached nobody else.
 */
@Singleton
public class ReadMessages implements EventListener {
	private final Map<UUID, Integer> counts = new ConcurrentHashMap<>();

	@SocialisticEvent
	public void onDelivered(ChatDeliveredEvent event) {
		FormattedChatMessage message = event.getChatMessage();
		UUID writer = message.getSender().getUniqueId();
		if (message.getRecipients().stream().allMatch(reader -> reader.getUniqueId().equals(writer))) return;

		message.getRecipients().forEach(reader -> counts.merge(reader.getUniqueId(), 1, Integer::sum));
	}

	@SocialisticEvent
	public void onLeft(SocialismusPlayerRemovedEvent event) {
		counts.remove(event.getPlayer().getUniqueId());
	}

	/**
	 * Starts counting anew for the players an announcement is sent to.
	 *
	 * @param players the players
	 */
	public void announced(@NotNull Collection<SocialismusPlayer> players) {
		players.forEach(player -> counts.remove(player.getUniqueId()));
	}

	/**
	 * Returns how many messages a player read since their last announcement.
	 *
	 * @param player the player
	 */
	public int of(@NotNull SocialismusPlayer player) {
		return counts.getOrDefault(player.getUniqueId(), 0);
	}
}
