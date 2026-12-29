package me.whereareiam.socialismus.module.bubbler.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Bubbler tells a player whose bubble cannot be shown, in
 * {@code modules/bubbler/languages/<language>.yml}.
 */
@Messages("bubbler")
public interface BubblerMessages {
	Help help();

	@Default("{@socialismus.messages.prefix}<white>There are no players online to send a bubble message to.</white>")
	Message noPlayers();

	@Default("{@socialismus.messages.prefix}<white>There are no players nearby to send a bubble message to.</white>")
	Message noNearbyPlayers();

	@Default("{@socialismus.messages.prefix}<white>There are no bubbles available to send a message with.</white>")
	Message noBubbleSelected();

	/**
	 * What the help says of the commands and their arguments. The commands' definitions refer to these texts.
	 */
	interface Help {
		Descriptions descriptions();
	}

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("Send a bubble message.")
		Message bubble();
	}
}
