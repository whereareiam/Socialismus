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
	Help help();

	Reload reload();

	Clear clear();

	Debug debug();

	/**
	 * {@code /socialismus help}. What it says of each command is {@code socialismus.help.*}.
	 */
	interface Help {
		/**
		 * What the help is of, in its title.
		 */
		@Default("Socialismus")
		Message host();
	}

	/**
	 * {@code /socialismus reload}.
	 */
	interface Reload {
		@Default("{@socialismus.messages.prefix}The configuration is <good>reloaded</good>.")
		Message done();

		@Default("{@socialismus.messages.prefix}The configuration was <bad>not reloaded</bad>: <soft>{exception}</soft>")
		Message failed(String exception);
	}

	/**
	 * {@code /socialismus clear}.
	 */
	interface Clear {
		@Default("{@socialismus.messages.prefix}You <bad>cannot clear</bad> what this player wrote.")
		Message bypassUser();

		@Default("{@socialismus.messages.prefix}There are <bad>no messages</bad> of <player>{player}</player>.")
		Message noUserHistory(String player);

		@Default("{@socialismus.messages.prefix}There is <bad>no message</bad> with the ID <name>{id}</name>.")
		Message noIdHistory(long id);

		@Default("{@socialismus.messages.prefix}There are <bad>no messages</bad> to clear.")
		Message noHistory();

		@Default("{@socialismus.messages.prefix}There are <bad>not enough messages</bad> to clear.")
		Message notEnoughHistory();

		@Default("{@socialismus.messages.prefix}The message is <good>cleared</good> from the chat.")
		Message cleared();

		@Default("{@socialismus.messages.prefix}You cleared <number>{amount}</number> {amount, plural, one {message} other {messages}} from the chat.")
		Message clearedAmount(long amount);
	}

	/**
	 * {@code /socialismus debug}.
	 */
	interface Debug {
		@Default({
				" ",
				" <heading>Socialismus</heading> Debug",
				"  Server version: <name>{serverVersion}</name>",
				"  Plugin version: <name>{pluginVersion}</name>",
				" ",
				"  Server platform: <name>{serverPlatform}</name>",
				"  Plugin platform: <name>{pluginPlatform}</name>",
				" ",
				"  Java version: <name>{javaVersion}</name>",
				"  Operating system: <name>{os}</name>",
				" ",
				"  Modules:",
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

		@Default("   <bar>-</bar> <name>{name}</name> <soft>{version}, made by {authors}</soft>")
		Message module(String name, String version, String authors);
	}
}
