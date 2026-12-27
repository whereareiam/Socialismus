package me.whereareiam.socialismus.common.chat.spy;

import me.whereareiam.socialismus.model.attribute.AttributeKey;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * The players on this server a chat message did not reach because its chat's {@code reaches} refused them.
 *
 * @param players the players
 */
public record Unreached(@NotNull Set<SocialismusPlayer> players) {
	/**
	 * Those a chat message did not reach; it never leaves the server.
	 */
	public static final AttributeKey<Unreached> ATTRIBUTE = AttributeKey.create("socialismus", "unreached", Unreached.class);
}
