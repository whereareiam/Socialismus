package me.whereareiam.socialismus.model.player;

import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.position.Position;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * A player this server does not host, known by their unique id and name, such as one on another server or one who is
 * offline. It holds data only: nothing can be sent to them from here, they hold no permissions here and are in no world
 * of this server, so conditions about them fail.
 */
public class AbsentPlayer extends SocialismusPlayer {
	/**
	 * Creates a player this server does not host.
	 *
	 * @param uniqueId the player's unique id
	 * @param username the player's name
	 */
	public AbsentPlayer(@NotNull UUID uniqueId, @NotNull String username) {
		super(uniqueId, username);
	}

	@Override
	public void send(@NotNull Message message) {
		// Reaches the player only where they are.
	}

	@Override
	public void send(@NotNull Display display) {
		// Reaches the player only where they are.
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		// Reaches the player only where they are.
	}

	/**
	 * The server that hosts a player words the texts that reach them, in their client's language.
	 */
	@Override
	public @NotNull Optional<Locale> getLanguage() {
		return Optional.empty();
	}

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return false;
	}

	@Override
	public @NotNull Audience getAudience() {
		return Audience.empty();
	}

	@Override
	public boolean isHostedHere() {
		return false;
	}

	@Override
	public @Nullable String getLocation() {
		return null;
	}

	@Override
	public @Nullable String getServer() {
		return null;
	}

	@Override
	public @Nullable Position getPosition() {
		return null;
	}

	@Override
	public @Nullable Position getEyePosition() {
		return null;
	}

	@Override
	public boolean isWithinRange(@NotNull SocialismusPlayer other, double range) {
		return false;
	}

	@Override
	public void playSound(@NotNull String sound, float volume, float pitch) {
		// Reaches the player only where they are.
	}
}
