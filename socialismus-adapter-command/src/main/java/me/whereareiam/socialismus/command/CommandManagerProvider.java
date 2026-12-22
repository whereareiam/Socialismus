package me.whereareiam.socialismus.command;

import com.google.inject.Provider;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import org.incendo.cloud.CommandManager;
import org.jetbrains.annotations.NotNull;

/**
 * Provides the platform's command manager, made once, when the first command needs it.
 */
public abstract class CommandManagerProvider implements Provider<CommandManager<SocialismusSender>> {
	private CommandManager<SocialismusSender> commandManager;

	@Override
	public CommandManager<SocialismusSender> get() {
		if (commandManager == null) commandManager = create();

		return commandManager;
	}

	/**
	 * Makes the platform's command manager.
	 *
	 * @return the command manager
	 */
	protected abstract @NotNull CommandManager<SocialismusSender> create();
}
