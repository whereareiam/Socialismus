package me.whereareiam.socialismus.module.essentials.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * Why Essentials' conditions refused a player. Administrators change these under {@code denied.essentials} in
 * Socialismus's own {@code languages/<language>/socialismus/conditions.yml}.
 */
@Messages("socialismus.conditions.denied.essentials")
public interface EssentialsReasons {
	Playtime playtime();

	/**
	 * {@code essentials:playtime}.
	 */
	interface Playtime {
		@Default("{@socialismus.messages.prefix}You have to play for another <number>{remaining}</number> before that.")
		Message missing(String remaining, String required);

		@Default("{@socialismus.messages.prefix}This is <bad>only for players</bad> with less than <number>{required}</number> of playtime.")
		Message reached(String required);
	}
}
