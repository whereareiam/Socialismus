package me.whereareiam.socialismus.platform.neoforge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import org.jetbrains.annotations.NotNull;

/**
 * What the game renamed between the Minecraft versions Socialismus is built for, as Minecraft names it from 1.21.11 on.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GameNames {
	/**
	 * Returns the world a player is in.
	 *
	 * @param player the player
	 * @return its id, such as {@code minecraft:overworld}
	 */
	public static @NotNull String world(@NotNull ServerPlayer player) {
		return player.level().dimension().identifier().toString();
	}

	/**
	 * Tells whether a player is an operator.
	 *
	 * @param player the player
	 * @return whether they are
	 */
	public static boolean isOperator(@NotNull ServerPlayer player) {
		return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	/**
	 * Creates a custom packet payload type id.
	 */
	public static <T extends CustomPacketPayload> @NotNull CustomPacketPayload.Type<T> payloadType(
			@NotNull String namespace,
			@NotNull String path
	) {
		return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(namespace, path));
	}
}
