package me.whereareiam.socialismus.platform.velocity.actor.console;

import com.velocitypowered.api.proxy.ConsoleCommandSource;
import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.AbstractSocialismusSender;
import me.whereareiam.socialismus.model.sender.SocialismusConsole;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;


/**
 * Abstract base class for all Velocity Console implementations.
 * Provides common functionality for wrapping Velocity ConsoleCommandSource.
 */
@Getter
public abstract class AbstractVelocitySocialismusConsole extends AbstractSocialismusSender implements SocialismusConsole {
	/**
	 * The underlying Velocity console command source
	 */
	@NotNull
	private final ConsoleCommandSource consoleCommandSource;

	/**
	 * Creates a new AbstractVelocitySocialismusConsole wrapping a console command source.
	 *
	 * @param consoleCommandSource The Velocity console command source
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	protected AbstractVelocitySocialismusConsole(@NotNull ConsoleCommandSource consoleCommandSource, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(messenger);
		this.consoleCommandSource = consoleCommandSource;
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		consoleCommandSource.sendMessage(message);
	}

	@Override
	@NotNull
	public Audience getAudience() {
		return consoleCommandSource;
	}
}

