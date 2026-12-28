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
	@Default("<bar>[</bar><soft>Spy</soft><bar>]</bar> {line}")
	Message line(Value line);

	/**
	 * What the chats are called in the other texts.
	 */
	@Default("chats")
	Message chats();

	/**
	 * What a player who writes in a chat that does not reach everyone is told.
	 */
	@Default("{@socialismus.messages.prefix}Staff <warn>can read</warn> what you write in <name>{chat}</name> chat.")
	Message notice(String chat);

	@Default("{@socialismus.messages.prefix}You <good>now spy</good> on <name>{subjects}</name>.")
	Message started(Value subjects);

	@Default("{@socialismus.messages.prefix}You <warn>no longer spy</warn> on <name>{subjects}</name>.")
	Message stopped(Value subjects);

	/**
	 * One part of what can be spied on, such as a single room.
	 */
	@Default("{subject}: {detail}")
	Message only(Value subject, String detail);

	@Default("{@socialismus.messages.prefix}There is <bad>nothing</bad> you may spy on here.")
	Message nothing();

	@Default("{@socialismus.messages.prefix}Spying on <name>{subject}</name> is <bad>not possible</bad> here.")
	Message unavailable(Value subject);

	@Default("{@socialismus.messages.prefix}You <bad>may not spy</bad> on <name>{subject}</name>.")
	Message refused(Value subject);

	@Default("{@socialismus.messages.prefix}There is <bad>nothing</bad> called <name>{subject}</name> to spy on.")
	Message unknown(String subject);

	@Default("{@socialismus.messages.prefix}There is <bad>nothing</bad> called <name>{detail}</name> to spy on in <name>{subject}</name>.")
	Message unknownDetail(String detail, Value subject);
}
