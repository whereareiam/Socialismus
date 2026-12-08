package me.whereareiam.socialismus.platform.paper.actor.console;

import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.AbstractSocialismusSender;
import me.whereareiam.socialismus.model.sender.SocialismusConsole;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;


/**
 * Abstract base class for all Paper Console implementations.
 * Provides common functionality for wrapping Bukkit ConsoleCommandSender.
 */
@Getter
public abstract class AbstractPaperSocialismusConsole extends AbstractSocialismusSender implements SocialismusConsole {
	/**
	 * The underlying Bukkit console sender
	 */
	@NotNull
	private final ConsoleCommandSender consoleSender;

	/**
	 * Creates a new AbstractPaperSocialismusConsole wrapping a console sender.
	 *
	 * @param consoleSender The Bukkit console sender
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	protected AbstractPaperSocialismusConsole(@NotNull ConsoleCommandSender consoleSender, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(messenger);
		this.consoleSender = consoleSender;
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		consoleSender.sendMessage(message);
	}

	@Override
	@NotNull
	public Audience getAudience() {
		return consoleSender;
	}
}

