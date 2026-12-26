package me.whereareiam.socialismus.service;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Runs the commands a config file names for something a player did, such as {@code mute {player} 10m}, as the console.
 * The console may do anything, so a player's name that could change a command runs none.
 */
public interface PlayerCommands {
	/**
	 * Runs commands for a player, one after another, as {@link PlatformInteractor#runAsConsole(String)} does.
	 *
	 * @param source   what names the commands, for the console when they cannot run, such as {@code rules.links}
	 * @param commands the commands without a leading slash
	 * @param player   the player's name, for {@code {player}}
	 * @param values   further values, such as {@code rule} for {@code {rule}}; only what an admin wrote, never a text
	 *                 of a player
	 */
	void run(@NotNull String source, @NotNull List<String> commands, @NotNull String player, @NotNull Map<String, String> values);
}
