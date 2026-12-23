package me.whereareiam.socialismus.testing.fixture.moderator;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Moderates the chat by words the journeys write: {@code forbidden} cancels a message, {@code rude} is censored, and
 * {@code secret} keeps the message from Carol.
 */
public final class JourneyModerator extends JavaPlugin implements Listener {
	@Override
	public void onEnable() {
		getServer().getPluginManager().registerEvents(this, this);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onChat(AsyncPlayerChatEvent event) {
		if (event.getMessage().contains("forbidden")) event.setCancelled(true);
		if (event.getMessage().contains("secret")) event.getRecipients().removeIf(player -> player.getName().equals("Carol"));

		event.setMessage(event.getMessage().replace("rude", "***"));
	}
}
