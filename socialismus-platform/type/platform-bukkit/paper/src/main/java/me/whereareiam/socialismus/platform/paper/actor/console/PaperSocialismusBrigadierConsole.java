package me.whereareiam.socialismus.platform.paper.actor.console;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Paper-specific implementation of Console for modern Brigadier command contexts.
 * Wraps Bukkit ConsoleCommandSender and stores the original CommandSourceStack for reverse mapping.
 * Used by modern PaperCommandManager (1.20.5+).
 */
@Getter
public class PaperSocialismusBrigadierConsole extends AbstractPaperSocialismusConsole {
	/**
	 * The original CommandSourceStack used to create this console
	 */
	@NotNull
	private final CommandSourceStack commandSourceStack;

	/**
	 * Creates a new PaperSocialismusBrigadierConsole wrapping a console sender with its CommandSourceStack.
	 *
	 * @param consoleSender      The Bukkit console sender
	 * @param commandSourceStack The original CommandSourceStack
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public PaperSocialismusBrigadierConsole(@NotNull ConsoleCommandSender consoleSender, @NotNull CommandSourceStack commandSourceStack, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(consoleSender, messenger);
		this.commandSourceStack = commandSourceStack;
	}
}