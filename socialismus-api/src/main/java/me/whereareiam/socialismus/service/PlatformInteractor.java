package me.whereareiam.socialismus.service;

import me.whereareiam.socialismus.type.BroadcastTarget;
import me.whereareiam.socialismus.type.Version;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Interface for platform-specific interactions in the Socialismus plugin system.
 * Provides methods for common server operations like broadcasting messages,
 * checking player permissions, and retrieving server information.
 *
 * <p>This interface abstracts platform-specific implementations (e.g., Bukkit, Velocity)
 * to ensure consistent behavior across different server platforms.</p>
 */
@SuppressWarnings("unused")
public interface PlatformInteractor {
	/**
	 * Broadcasts a message to the specified target(s).
	 *
	 * @param component The message to broadcast
	 * @param target    Where to send it: ALL (players+console), PLAYERS, or CONSOLE.
	 */
	void broadcast(Component component, BroadcastTarget target);

	/**
	 * Shorthand for broadcast(component, ALL);
	 */
	default void broadcast(Component component) {
		broadcast(component, BroadcastTarget.ALL);
	}

	/**
	 * Runs a command as the console, on the thread the platform runs commands on; it returns before the command ran.
	 * On a proxy, the proxy's own console runs it, which does not know the commands of the servers behind it. The
	 * console may do anything, so never put a text a player wrote into the command.
	 *
	 * @param command the command without its leading slash, such as {@code kit starter Steve}
	 */
	void runAsConsole(@NotNull String command);

	/**
	 * Checks if a player has a specific permission.
	 *
	 * @param username   The player's username
	 * @param permission The permission to check
	 * @return true if the player has the permission, false otherwise
	 */
	boolean hasPermission(String username, String permission);

	/**
	 * Gets a list of all online players' usernames.
	 *
	 * @return A list of usernames of online players
	 */
	List<String> getOnlinePlayers();

	/**
	 * Gets the current number of online players.
	 *
	 * @return The number of online players
	 */
	int getOnlinePlayersCount();

	/**
	 * Gets the current server version.
	 *
	 * @return The server version information
	 */
	Version getServerVersion();
}