package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What staff who read the texts of others are told, and what they read, in {@code languages/<language>/socialismus/spy.yml}.
 */
@Messages("socialismus.spy")
public interface SpyMessages {
	/**
	 * A chat line staff would not have read, as it is shown to them.
	 */
	@Default("<dark_gray>[<gray>Spy</gray>]</dark_gray> {line}")
	Message line(Value line);

	/**
	 * What the chats are called in the other texts.
	 */
	@Default("chats")
	Message chats();

	/**
	 * What a player who writes in a chat that does not reach everyone is told.
	 */
	@Default("{@socialismus.messages.prefix}<white>Staff can read what you write in <gray>{chat}</gray> chat.")
	Message notice(String chat);

	@Default("{@socialismus.messages.prefix}<white>You now spy on <gray>{subjects}</gray>.")
	Message started(Value subjects);

	@Default("{@socialismus.messages.prefix}<white>You no longer spy on <gray>{subjects}</gray>.")
	Message stopped(Value subjects);

	/**
	 * One part of what can be spied on, such as a single room.
	 */
	@Default("{subject}: {detail}")
	Message only(Value subject, String detail);

	@Default("{@socialismus.messages.prefix}<white>There is nothing you may spy on here.")
	Message nothing();

	@Default("{@socialismus.messages.prefix}<white>Nobody can spy on <gray>{subject}</gray> here.")
	Message unavailable(Value subject);

	@Default("{@socialismus.messages.prefix}<white>You may not spy on <gray>{subject}</gray>.")
	Message refused(Value subject);

	@Default("{@socialismus.messages.prefix}<gray>{subject}</gray> <white>is nothing to spy on.")
	Message unknown(String subject);

	@Default("{@socialismus.messages.prefix}<white>There is no <gray>{detail}</gray> to spy on in <gray>{subject}</gray>.")
	Message unknownDetail(String detail, Value subject);
}
