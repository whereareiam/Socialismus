package me.whereareiam.socialismus.platform.bukkit.actor.console;

import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.bukkit.audience.SenderAudiences;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Bukkit-specific implementation of Console for command contexts.
 * Wraps Bukkit ConsoleCommandSender and stores the original CommandSender for reverse mapping.
 * Used by LegacyPaperCommandManager.
 */
@Getter
public class BukkitSocialismusCommandConsole extends AbstractBukkitSocialismusConsole {
	/**
	 * The original CommandSender used to create this console
	 */
	@NotNull
	private final CommandSender commandSender;

	/**
	 * Creates a new BukkitSocialismusCommandConsole wrapping a console sender with its CommandSender.
	 *
	 * @param consoleSender The Bukkit console sender
	 * @param commandSender The original CommandSender
	 * @param audiences     The audiences that reach the sender
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public BukkitSocialismusCommandConsole(@NotNull ConsoleCommandSender consoleSender, @NotNull CommandSender commandSender, @NotNull SenderAudiences audiences, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(consoleSender, audiences, messenger);
		this.commandSender = commandSender;
	}
}

