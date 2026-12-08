package me.whereareiam.socialismus.platform.paper.actor.player;

import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Paper-specific implementation of SocialismusPlayer for legacy command contexts.
 * Wraps a Bukkit Player and stores the original CommandSender for reverse mapping.
 * Used by LegacyPaperCommandManager.
 */
@Getter
public class PaperSocialismusCommandPlayer extends AbstractPaperSocialismusPlayer {
	/**
	 * The original CommandSender used to create this actor
	 */
	@NotNull
	private final CommandSender commandSender;

	/**
	 * Creates a new PaperSocialismusCommandPlayer wrapping a Bukkit actor with its CommandSender.
	 *
	 * @param bukkitPlayer  The Bukkit actor to wrap
	 * @param commandSender The original CommandSender
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public PaperSocialismusCommandPlayer(@NotNull Player bukkitPlayer, @NotNull CommandSender commandSender, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(bukkitPlayer, messenger);
		this.commandSender = commandSender;
	}
}