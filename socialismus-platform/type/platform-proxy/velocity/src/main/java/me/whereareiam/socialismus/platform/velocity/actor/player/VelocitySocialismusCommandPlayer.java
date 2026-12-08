package me.whereareiam.socialismus.platform.velocity.actor.player;

import com.velocitypowered.api.command.CommandSource;
import lombok.Getter;
import com.velocitypowered.api.proxy.Player;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Velocity-specific implementation of SocialismusPlayer for command contexts.
 * Wraps a Velocity Player and stores the original CommandSource for reverse mapping.
 * Used by VelocityCommandManager.
 */
@Getter
public class VelocitySocialismusCommandPlayer extends AbstractVelocitySocialismusPlayer {
	/**
	 * The original CommandSource used to create this actor
	 */
	@NotNull
	private final CommandSource commandSource;

	/**
	 * Creates a new VelocitySocialismusCommandPlayer wrapping a Velocity player with its CommandSource.
	 *
	 * @param velocityPlayer The Velocity player to wrap
	 * @param commandSource  The original CommandSource
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	public VelocitySocialismusCommandPlayer(@NotNull Player velocityPlayer, @NotNull CommandSource commandSource, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(velocityPlayer, messenger);
		this.commandSource = commandSource;
	}
}

