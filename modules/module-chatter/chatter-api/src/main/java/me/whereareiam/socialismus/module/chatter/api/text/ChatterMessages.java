package me.whereareiam.socialismus.module.chatter.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Chatter tells players, in {@code modules/chatter/languages/<language>.yml}. The rules in
 * {@code answers/} pull these texts in, such as {@code {@chatter.name}}, and any others admins add to the file.
 */
@Messages("chatter")
public interface ChatterMessages {
	Help help();

	/**
	 * The name the default answers are signed with.
	 */
	@Default("<aqua>Helper</aqua>")
	Message name();

	/**
	 * What {@code /ask} tells when no rule fits.
	 */
	@Default("{@socialismus.messages.prefix}<white>I don't know that one.")
	Message unknown();

	Answers answers();

	/**
	 * The answers of the default rules.
	 */
	interface Answers {
		@Default("Type <aqua>/help</aqua> to see the commands you may use.")
		Message commands();

		@Default("Our address is <aqua>play.example.com</aqua>.")
		Message serverAddress();

		@Default("Hold a golden shovel and click two opposite corners of your land.")
		Message claimHelp();

		@Default("Here is your starter kit, <aqua>{player}</aqua>. Have fun!")
		Message starterKit(String player);
	}

	/**
	 * What the help says of the commands and their arguments. The commands' definitions refer to these texts.
	 */
	interface Help {
		Descriptions descriptions();

		Arguments arguments();
	}

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("Ask a question without writing it in chat.")
		Message ask();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Question")
		Message question();
	}
}
