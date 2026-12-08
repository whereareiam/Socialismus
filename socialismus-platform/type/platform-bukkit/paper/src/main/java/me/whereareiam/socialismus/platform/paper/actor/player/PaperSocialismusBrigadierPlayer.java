package me.whereareiam.socialismus.platform.paper.actor.player;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Paper-specific implementation of SocialismusPaper for modern Brigadier command contexts.
 * Wraps a Bukkit Player and stores the original CommandSourceStack for reverse mapping.
 * Used by modern PaperCommandManager (1.20.5+).
 */
@Getter
public class PaperSocialismusBrigadierPlayer extends AbstractPaperSocialismusPlayer {
	/**
	 * The original CommandSourceStack used to create this actor
	 */
	@NotNull
	private final CommandSourceStack commandSourceStack;

	/**
	 * Creates a new PaperSocialismusBrigadierPlayer wrapping a Bukkit actor with its CommandSourceStack.
	 *
	 * @param bukkitPlayer       The Bukkit actor to wrap
	 * @param commandSourceStack The original CommandSourceStack
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public PaperSocialismusBrigadierPlayer(@NotNull Player bukkitPlayer, @NotNull CommandSourceStack commandSourceStack, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(bukkitPlayer, messenger);
		this.commandSourceStack = commandSourceStack;
	}
}