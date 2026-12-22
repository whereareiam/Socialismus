package me.whereareiam.socialismus.platform.neoforge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * What the game renamed between the Minecraft versions Socialismus is built for, as Minecraft 1.21.1 names it.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GameNames {
	// The level from which an operator may use the game's own administrative commands.
	private static final int OPERATOR = 2;

	/**
	 * Returns the world a player is in.
	 *
	 * @param player the player
	 * @return its id, such as {@code minecraft:overworld}
	 */
	public static @NotNull String world(@NotNull ServerPlayer player) {
		return player.level().dimension().location().toString();
	}

	/**
	 * Tells whether a player is an operator.
	 *
	 * @param player the player
	 * @return whether they are
	 */
	public static boolean isOperator(@NotNull ServerPlayer player) {
		return player.hasPermissions(OPERATOR);
	}
}
