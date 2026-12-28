package me.whereareiam.socialismus.command.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Socialismus's own commands tell their senders, in {@code languages/<language>/socialismus/commands.yml}. Commandant's
 * texts, the help, its pages and what a refused or mistyped command is told, are {@code command.*}.
 */
@Messages("socialismus.commands")
public interface CommandMessages {
	Reload reload();

	Clear clear();

	Debug debug();

	/**
	 * {@code /socialismus reload}.
	 */
	interface Reload {
		@Default("{@socialismus.messages.prefix}<white>Configuration reloaded <green>successfully</green>!</white>")
		Message done();

		@Default("{@socialismus.messages.prefix}<white>An error occurred while reloading the configuration:</white> <gray>{exception}</gray>")
		Message failed(String exception);
	}

	/**
	 * {@code /socialismus clear}.
	 */
	interface Clear {
		@Default("{@socialismus.messages.prefix}<white>You can't clear chat history from this user</white>")
		Message bypassUser();

		@Default("{@socialismus.messages.prefix}<white>No chat history found for user <gray>{player}</gray></white>")
		Message noUserHistory(String player);

		@Default("{@socialismus.messages.prefix}<white>No chat history found for ID <gray>{id}</gray></white>")
		Message noIdHistory(long id);

		@Default("{@socialismus.messages.prefix}<white>No chat history found</white>")
		Message noHistory();

		@Default("{@socialismus.messages.prefix}<white>Not enough chat history entries to clear</white>")
		Message notEnoughHistory();

		@Default("{@socialismus.messages.prefix}<white>Successfully deleted message from chat history</white>")
		Message cleared();

		@Default("{@socialismus.messages.prefix}<white>Successfully cleared <gray>{amount}</gray>x chat history entries</white>")
		Message clearedAmount(long amount);
	}

	/**
	 * {@code /socialismus debug}.
	 */
	interface Debug {
		@Default({
				" ",
				"<gold><bold> Socialismus</bold> <white>Debug",
				"<white>  Server version: <gray>{serverVersion}</gray>",
				"<white>  Plugin version: <gray>{pluginVersion}</gray>",
				" ",
				"<white>  Server platform: <aqua>{serverPlatform}</aqua>",
				"<white>  Plugin platform: <aqua>{pluginPlatform}</aqua>",
				" ",
				"<white>  Java version: <yellow>{javaVersion}</yellow>",
				"<white>  Operating system: <yellow>{os}</yellow>",
				" ",
				"<white>  Modules: ",
				"{modules}",
				" "
		})
		Message info(
				String serverVersion,
				String pluginVersion,
				String serverPlatform,
				String pluginPlatform,
				String javaVersion,
				String os,
				Value modules
		);

		@Default("<dark_gray>   - <hover:show_text:\"<white>Made by {authors}\"><green>{name}</green> <gray>[{version}]</gray></hover>")
		Message module(String name, String version, String authors);
	}
}
