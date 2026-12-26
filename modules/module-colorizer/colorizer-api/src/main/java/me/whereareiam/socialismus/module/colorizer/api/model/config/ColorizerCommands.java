package me.whereareiam.socialismus.module.colorizer.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.socialismus.model.CommandDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * The commands of Colorizer, {@code commands} in its working directory: {@code color}, {@code color-list},
 * {@code color-preview}, {@code color-off} and {@code color-set}.
 */
@Getter
@ToString
public class ColorizerCommands {
	private final @NotNull Behavior behavior = new Behavior();

	/**
	 * The definition of each command, by its name.
	 */
	private final @NotNull Map<String, CommandDefinition> commands = new HashMap<>();

	/**
	 * How the commands behave.
	 */
	@Getter
	@Setter
	@ToString
	public static class Behavior {
		/**
		 * How many palettes {@code /color} shows on a page.
		 */
		private int listPageSize;
	}
}
