package me.whereareiam.socialismus.module.warden.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

import java.time.Instant;

/**
 * What Warden tells players and staff, in {@code modules/warden/languages/<language>.yml}. The rules in {@code rules/}
 * pull these texts in, such as {@code {@warden.links}}, and any others admins add to the file.
 */
@Messages("warden")
public interface WardenMessages {
	Help help();

	/**
	 * What a player is told whose text a rule refused without words of its own.
	 */
	@Default("{@socialismus.messages.prefix}<white>Your message was not sent, because it breaks the rules.")
	Message refused();

	/**
	 * What a player is told whose chat message was taken out of the chat, by a rule without words of its own.
	 */
	@Default("{@socialismus.messages.prefix}<white>Your message was removed, because it breaks the rules.")
	Message removed();

	/**
	 * What the staff is told of a broken rule.
	 */
	@Default("{@socialismus.messages.prefix}<gray>{player}</gray> <white>broke <gray>{rules}</gray> in <gray>{place}</gray>: {message}")
	Message staffNotice(String player, String rules, String place, String message);

	/**
	 * What the staff reads as {@code {message}} when the text is confidential.
	 */
	@Default("<dark_gray>(not shown, it is private)</dark_gray>")
	Message hidden();

	@Default("{@socialismus.messages.prefix}<white>Slurs are not tolerated here.")
	Message slurs();

	@Default("{@socialismus.messages.prefix}<white>You may not send links or addresses.")
	Message links();

	@Default("{@socialismus.messages.prefix}<white>Please do not repeat yourself.")
	Message repeated();

	@Default("{@socialismus.messages.prefix}<white>You write too fast, wait a moment.")
	Message flood();

	Offences offences();

	/**
	 * What {@code /socialismus offences} and {@code /socialismus forgive} tell.
	 */
	interface Offences {
		@Default("{@socialismus.messages.prefix}<white>Offences of <gray>{player}</gray>:")
		Message header(String player);

		@Default("<dark_gray>-</dark_gray> <white>{rule}: <gray>{times}</gray>, last on <gray>{last, date, medium} {last, time, short}</gray>")
		Message rule(String rule, long times, Instant last);

		@Default("{@socialismus.messages.prefix}<gray>{player}</gray> <white>has no offences.")
		Message none(String player);

		@Default("{@socialismus.messages.prefix}<white>Forgot the offences of <gray>{player}</gray>.")
		Message forgiven(String player);
	}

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
		@Default("See which rules a player broke, how often and when.")
		Message offences();

		@Default("Forget the offences of a player.")
		Message forgive();
	}
}
