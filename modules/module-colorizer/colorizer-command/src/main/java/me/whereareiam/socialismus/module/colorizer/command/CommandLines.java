package me.whereareiam.socialismus.module.colorizer.command;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Writes the command lines a click runs, with the aliases an admin gave the commands.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandLines {
	private final Provider<ColorizerCommands> commands;

	/**
	 * Writes a command line.
	 *
	 * @param command   the command's name in {@code commands}, such as {@code color-preview}
	 * @param arguments its arguments
	 * @return the line, such as {@code /color preview sunset}; empty when the command is turned off
	 */
	public @NotNull Optional<String> line(@NotNull String command, @NotNull String... arguments) {
		CommandDefinition definition = commands.get().getCommands().get(command);
		if (definition == null || !definition.isEnabled() || definition.getAliases().isEmpty()) return Optional.empty();

		String alias = definition.getAliases().getFirst();

		return Optional.of(arguments.length == 0 ? "/" + alias : "/" + alias + " " + String.join(" ", arguments));
	}
}
