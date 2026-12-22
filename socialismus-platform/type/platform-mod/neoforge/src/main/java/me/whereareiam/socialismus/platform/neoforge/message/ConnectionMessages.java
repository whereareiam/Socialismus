package me.whereareiam.socialismus.platform.neoforge.message;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.config.Settings;
import org.jetbrains.annotations.Nullable;

/**
 * Whether the game tells everyone that a player joined or left, as the settings say. NeoForge has no event for these
 * messages, so the game asks here, through Socialismus's mixins.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ConnectionMessages {
	// The game's classes are made by the game, so what they ask cannot be injected into them.
	private static volatile @Nullable ConnectionMessages current;

	private final Provider<Settings> settings;

	/**
	 * Tells whether the game shows that a player joined.
	 *
	 * @return whether it does; it does while Socialismus is not running
	 */
	public static boolean showsJoin() {
		ConnectionMessages messages = current;

		return messages == null || messages.settings.get().getVanilla().isJoinMessage();
	}

	/**
	 * Tells whether the game shows that a player left.
	 *
	 * @return whether it does; it does while Socialismus is not running
	 */
	public static boolean showsQuit() {
		ConnectionMessages messages = current;

		return messages == null || messages.settings.get().getVanilla().isQuitMessage();
	}

	/** Has the game ask these settings. */
	public void start() {
		current = this;
	}

	/** Has the game show its messages again. */
	public void stop() {
		current = null;
	}
}
