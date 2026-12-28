package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * Texts a module declares outside its own id, as it does for why its conditions refuse a player.
 */
@Messages("socialismus.conditions.denied.greeter")
interface GreeterReasons {
	@Default("Too new")
	Message below();
}
