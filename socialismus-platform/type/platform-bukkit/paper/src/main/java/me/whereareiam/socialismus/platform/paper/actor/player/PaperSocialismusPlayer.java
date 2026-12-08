package me.whereareiam.socialismus.platform.paper.actor.player;

import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Paper-specific implementation of SocialismusPlayer.
 * Wraps a Bukkit Player and provides direct access to platform-specific functionality.
 * This is the base variant without command context storage.
 */
public class PaperSocialismusPlayer extends AbstractPaperSocialismusPlayer {
	/**
	 * Creates a new PaperSocialismusPlayer wrapping a Bukkit actor.
	 *
	 * @param bukkitPlayer The Bukkit actor to wrap
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public PaperSocialismusPlayer(@NotNull Player bukkitPlayer, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(bukkitPlayer, messenger);
	}
}