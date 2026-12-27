package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueCommands;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

/**
 * Spells Dialogue's commands as an admin named them, for the texts players click.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandLines {
	private final Provider<DialogueCommands> commands;

	/**
	 * Makes a text run a command when a player clicks it. A text cannot do that itself, so no translation can make a
	 * player run something.
	 *
	 * @param text      what is clicked
	 * @param command   the command's key in {@code commands}
	 * @param arguments what follows it
	 * @return the text as a value of another
	 */
	public @NotNull Value button(@NotNull Message text, @NotNull String command, @NotNull String... arguments) {
		CommandDefinition definition = commands.get().getCommands().get(command);
		List<String> aliases = definition == null ? null : definition.getAliases();
		String name = aliases == null || aliases.isEmpty() ? command : aliases.getFirst();
		String line = "/" + String.join(" ", Stream.concat(Stream.of(name), Stream.of(arguments)).toList());

		return Value.linked(Value.nested(text), Value.Link.runCommand(line));
	}
}
