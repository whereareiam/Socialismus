package me.whereareiam.socialismus.platform.paper.mapper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.paper.actor.console.PaperSocialismusCommandConsole;
import me.whereareiam.socialismus.platform.paper.actor.console.PaperSocialismusConsole;
import me.whereareiam.socialismus.platform.paper.actor.player.PaperSocialismusCommandPlayer;
import me.whereareiam.socialismus.platform.paper.actor.player.PaperSocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.SenderMapper;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandSenderMapper implements SenderMapper<CommandSender, SocialismusSender> {
	private final PlayerRegistry playerRegistry;
	private final TextService texts;

	@Override
	public @NonNull SocialismusSender map(@NonNull CommandSender source) {
		if (source instanceof ConsoleCommandSender consoleSender)
			return new PaperSocialismusCommandConsole(consoleSender, source, texts.messenger());

		if (source instanceof Player player) {
			PaperSocialismusCommandPlayer mapped = new PaperSocialismusCommandPlayer(player, source, texts.messenger());
			playerRegistry.syncPlayerData(mapped);
			return mapped;
		}

		throw new UnsupportedOperationException("Unsupported command sender type: " + source.getClass().getName());
	}

	@Override
	public @NonNull CommandSender reverse(@NonNull SocialismusSender actor) {
		// Only command-context types are supported for reverse mapping
		if (actor instanceof PaperSocialismusCommandPlayer commandPlayer)
			return commandPlayer.getCommandSender();

		if (actor instanceof PaperSocialismusCommandConsole commandConsole)
			return commandConsole.getCommandSender();

		// If base types are passed, it means they were created outside command context
		if (actor instanceof PaperSocialismusPlayer || actor instanceof PaperSocialismusConsole) {
			throw new UnsupportedOperationException(
					"Cannot reverse map base SocialismusSender types to CommandSender. " +
							"Base PaperSocialismusPlayer/Console are for non-command contexts only. " +
							"SocialismusSender was not created by CommandSenderMapper."
			);
		}

		throw new UnsupportedOperationException("Cannot reverse map SocialismusSender to CommandSender - unknown actor type: " + actor.getClass().getName());
	}
}
