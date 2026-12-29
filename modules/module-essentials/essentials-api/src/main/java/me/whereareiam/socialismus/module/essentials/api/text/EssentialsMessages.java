package me.whereareiam.socialismus.module.essentials.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Essentials tells players, in {@code modules/essentials/languages/<language>.yml}; the texts of each feature
 * stand in a section of their own there.
 */
@Messages("essentials")
public interface EssentialsMessages {
	Help help();

	Features features();

	@Default("{@socialismus.messages.prefix}<white>There is no chat <gray>{chat}</gray>.</white>")
	Message unknownChat(String chat);

	/**
	 * {@code /socialismus features}, and what the command of a feature that is off says.
	 */
	interface Features {
		@Default({" ", "<gold><bold> Socialismus</bold> <white>Features", " ", "{features}", " "})
		Message list(Value features);

		@Default("  <dark_gray>- <green>{feature}")
		Message on(String feature);

		@Default("  <dark_gray>- <red>{feature} <gray>(off)")
		Message off(String feature);

		@Default("{@socialismus.messages.prefix}<white>The feature <gray>{feature}</gray> of Essentials is turned off.</white>")
		Message unavailable(String feature);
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
		@Default("Shows which features of Essentials are on.")
		Message features();

		@Default("Stop everyone from writing in a chat.")
		Message chatLock();

		@Default("Let players write in a locked chat again.")
		Message chatUnlock();

		@Default("Let players write in a chat only every so often, or stop that.")
		Message chatSlow();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Duration, such as 30s")
		Message duration();
	}
}
