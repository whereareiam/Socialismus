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
	@Default("{@socialismus.messages.prefix}<white>There are no players online to send a bubble message to.</white>")
	Message noPlayers();

	@Default("{@socialismus.messages.prefix}<white>There are no players nearby to send a bubble message to.</white>")
	Message noNearbyPlayers();

	@Default("{@socialismus.messages.prefix}<white>There are no bubbles available to send a message with.</white>")
	Message noBubbleSelected();
}
