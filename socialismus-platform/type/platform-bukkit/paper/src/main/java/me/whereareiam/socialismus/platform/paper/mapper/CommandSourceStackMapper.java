package me.whereareiam.socialismus.platform.paper.mapper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.paper.actor.console.PaperSocialismusBrigadierConsole;
import me.whereareiam.socialismus.platform.paper.actor.console.PaperSocialismusConsole;
import me.whereareiam.socialismus.platform.paper.actor.player.PaperSocialismusBrigadierPlayer;
import me.whereareiam.socialismus.platform.paper.actor.player.PaperSocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.SenderMapper;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandSourceStackMapper implements SenderMapper<CommandSourceStack, SocialismusSender> {
	private final PlayerRegistry playerRegistry;
	private final TextService texts;

	@Override
	public @NonNull SocialismusSender map(@NonNull CommandSourceStack source) {
		// Handle console sender
		if (source.getSender() instanceof ConsoleCommandSender consoleSender) {
			return new PaperSocialismusBrigadierConsole(consoleSender, source, texts.messenger());
		}

		// Handle Brigadier's NullCommandSender
		if (source.getSender().getClass().getName().equals("io.papermc.paper.brigadier.NullCommandSender")) {
			// NullCommandSender is used for command blocks and other non-actor sources
			// We treat it as console for compatibility
			ConsoleCommandSender console = (ConsoleCommandSender) source.getSender();
			return new PaperSocialismusBrigadierConsole(console, source, texts.messenger());
		}

		if (source.getSender() instanceof Player player) {
			PaperSocialismusBrigadierPlayer mapped = new PaperSocialismusBrigadierPlayer(player, source, texts.messenger());
			playerRegistry.syncPlayerData(mapped);
			return mapped;
		}

		throw new UnsupportedOperationException("Unsupported command source type: " + source.getSender().getClass().getName());
	}

	@Override
	public @NonNull CommandSourceStack reverse(@NonNull SocialismusSender actor) {
		// Only brigadier-context types are supported for reverse mapping
		if (actor instanceof PaperSocialismusBrigadierPlayer brigadierPlayer) {
			return brigadierPlayer.getCommandSourceStack();
		}

		if (actor instanceof PaperSocialismusBrigadierConsole brigadierConsole) {
			return brigadierConsole.getCommandSourceStack();
		}

		// If base types are passed, it means they were created outside command context
		if (actor instanceof PaperSocialismusPlayer || actor instanceof PaperSocialismusConsole) {
			throw new UnsupportedOperationException(
					"Cannot reverse map base SocialismusSender types to CommandSourceStack. " +
							"Base PaperInterceptPlayer/Console are for non-command contexts only. " +
							"SocialismusSender was not created by CommandSourceStackMapper."
			);
		}

		throw new UnsupportedOperationException("Cannot reverse map SocialismusSender to CommandSourceStack - unknown actor type: " + actor.getClass().getName());
	}
}
