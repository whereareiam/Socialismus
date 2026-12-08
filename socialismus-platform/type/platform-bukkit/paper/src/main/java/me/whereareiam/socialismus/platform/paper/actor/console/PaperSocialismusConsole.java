package me.whereareiam.socialismus.platform.paper.actor.console;

import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Paper-specific implementation of Console.
 * Wraps Bukkit ConsoleCommandSender for command execution.
 * This is the base variant without command context storage.
 */
public class PaperSocialismusConsole extends AbstractPaperSocialismusConsole {
	/**
	 * Creates a new PaperSocialismusConsole wrapping a console sender.
	 *
	 * @param consoleSender The Bukkit console sender
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public PaperSocialismusConsole(@NotNull ConsoleCommandSender consoleSender, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(consoleSender, messenger);
	}
}