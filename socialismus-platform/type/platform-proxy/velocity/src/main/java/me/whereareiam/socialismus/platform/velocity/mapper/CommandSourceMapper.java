package me.whereareiam.socialismus.platform.velocity.mapper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.velocity.actor.console.VelocitySocialismusCommandConsole;
import me.whereareiam.socialismus.platform.velocity.actor.player.VelocitySocialismusCommandPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.SenderMapper;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandSourceMapper implements SenderMapper<CommandSource, SocialismusSender> {
	private final PlayerRegistry playerRegistry;
	private final TextService texts;

	@Override
	public @NonNull SocialismusSender map(@NonNull CommandSource source) {
		// Handle console sender
		if (source instanceof ConsoleCommandSource consoleCommandSource)
			return new VelocitySocialismusCommandConsole(consoleCommandSource, source, texts.messenger());

		if (source instanceof Player player) {
			VelocitySocialismusCommandPlayer mapped = new VelocitySocialismusCommandPlayer(player, source, texts.messenger());
			playerRegistry.syncPlayerData(mapped);
			return mapped;
		}

		throw new UnsupportedOperationException("Unsupported command source type: " + source.getClass().getName());
	}

	@Override
	public @NonNull CommandSource reverse(@NonNull SocialismusSender actor) {
		// Only command-context types are supported for reverse mapping
		if (actor instanceof VelocitySocialismusCommandPlayer commandPlayer)
			return commandPlayer.getCommandSource();

		if (actor instanceof VelocitySocialismusCommandConsole commandConsole)
			return commandConsole.getCommandSource();

		// If base types are passed, it means they were created outside command context
		throw new UnsupportedOperationException(
				"Cannot reverse map base SocialismusSender types to CommandSource. " +
						"Base SocialismusSender types are for non-command contexts only. " +
						"SocialismusSender was not created by CommandSourceMapper."
		);
	}
}
