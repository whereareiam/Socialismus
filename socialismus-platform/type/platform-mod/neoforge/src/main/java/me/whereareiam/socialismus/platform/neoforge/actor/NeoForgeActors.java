package me.whereareiam.socialismus.platform.neoforge.actor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.platform.neoforge.permission.NeoForgePermissions;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Makes Socialismus's players and console of NeoForge's, and registers the players this server hosts.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class NeoForgeActors {
	private final PlayerRegistry playerRegistry;
	private final TextService texts;
	private final NeoForgePermissions permissions;

	/**
	 * Returns the player behind the source of a command, registered.
	 *
	 * @param player the player
	 * @param source what the command came from
	 * @return Socialismus's player
	 */
	public @NotNull NeoForgeSocialismusPlayer player(@NotNull ServerPlayer player, @NotNull CommandSourceStack source) {
		NeoForgeSocialismusPlayer mapped = new NeoForgeSocialismusPlayer(player, source, texts.messenger(), permissions);
		playerRegistry.syncPlayerData(mapped);

		return mapped;
	}

	/**
	 * Returns the console, which everything that is no player acts as, such as a command block.
	 *
	 * @param source what the command came from
	 * @return the console
	 */
	public @NotNull NeoForgeSocialismusConsole console(@NotNull CommandSourceStack source) {
		return new NeoForgeSocialismusConsole(source, texts.messenger());
	}
}
