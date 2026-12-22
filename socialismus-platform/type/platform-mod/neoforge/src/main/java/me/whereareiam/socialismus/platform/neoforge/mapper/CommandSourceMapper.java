package me.whereareiam.socialismus.platform.neoforge.mapper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.neoforge.actor.NeoForgeActors;
import me.whereareiam.socialismus.platform.neoforge.actor.NeoForgeSocialismusConsole;
import me.whereareiam.socialismus.platform.neoforge.actor.NeoForgeSocialismusPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.SenderMapper;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandSourceMapper implements SenderMapper<CommandSourceStack, SocialismusSender> {
	private final NeoForgeActors actors;

	@Override
	public @NonNull SocialismusSender map(@NonNull CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();

		return player == null ? actors.console(source) : actors.player(player, source);
	}

	@Override
	public @NonNull CommandSourceStack reverse(@NonNull SocialismusSender actor) {
		if (actor instanceof NeoForgeSocialismusPlayer player) return player.getSource();
		if (actor instanceof NeoForgeSocialismusConsole console) return console.getSource();

		throw new UnsupportedOperationException("Not a sender of this server's commands: " + actor.getClass().getName());
	}
}
