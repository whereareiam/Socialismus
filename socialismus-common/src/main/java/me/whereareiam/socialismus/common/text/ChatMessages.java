package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What chats tell players, in {@code languages/<language>/socialismus/chat.yml}. A chat's {@code requires:} lines and the
 * showcase chats pull in more of them, such as {@code {@socialismus.chat.shout-unheard}}; admins add their own keys to the file.
 */
@Messages("socialismus.chat")
public interface ChatMessages {
	@Default("{@socialismus.messages.prefix}There is <bad>no chat</bad> for this message.")
	Message noChatMatch();

	@Default("{@socialismus.messages.prefix}There is <bad>no format</bad> for this message.")
	Message noFormatMatch();

	@Default("{@socialismus.messages.prefix}There is <bad>no fallback chat</bad>.")
	Message noFallbackChat();

	@Default("{@socialismus.messages.prefix}Your message is <bad>empty</bad>.")
	Message emptyMessage();

	@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad>.")
	Message nobody();

	/**
	 * What a player is told when their text was not sent because checking it failed.
	 */
	@Default("{@socialismus.messages.prefix}Your message could not be checked, so it was <bad>not sent</bad>.")
	Message unchecked();

	/**
	 * The button beside a chat line that removes it, for players who may clear chat history.
	 */
	@Default("<soft>[</soft><bad>X</bad><soft>]</soft> ")
	Message clearButton();

	@Default("{@socialismus.messages.prefix}Your shout <bad>reached nobody</bad> within <number>{blocks}</number> blocks.")
	Message shoutUnheard(String blocks);

	@Default("{@socialismus.messages.prefix}You have to <bad>join a town</bad> to write in <name>{chat}</name> chat.")
	Message townNeeded(String chat);

	Toggle toggle();

	Switched switched();

	Denied denied();

	/**
	 * What a player who turns a chat off or on is told.
	 */
	interface Toggle {
		@Default("{@socialismus.messages.prefix}You <warn>no longer see</warn> the <name>{chat}</name> chat.")
		Message off(String chat);

		@Default("{@socialismus.messages.prefix}You <good>see</good> the <name>{chat}</name> chat again.")
		Message on(String chat);

		@Default("{@socialismus.messages.prefix}The <name>{chat}</name> chat <bad>cannot be turned</bad> off.")
		Message notToggleable(String chat);

		@Default("{@socialismus.messages.prefix}There is <bad>no chat</bad> called <name>{chat}</name>.")
		Message unknown(String chat);

		@Default("{@socialismus.messages.prefix}Chats <bad>cannot be turned</bad> off here.")
		Message unavailable();
	}

	/**
	 * What a player is told whose chat a chat's command, such as {@code /staff}, switches there or back.
	 */
	interface Switched {
		@Default("{@socialismus.messages.prefix}You <good>now write</good> in <name>{chat}</name> chat. Type <command>{command}</command> again to stop.")
		Message on(String chat, String command);

		@Default("{@socialismus.messages.prefix}You <warn>no longer write</warn> in <name>{chat}</name> chat.")
		Message off(String chat);
	}

	/**
	 * Why a chat refused a player, by the reason of its condition; they come before {@code socialismus.conditions.denied.*}.
	 */
	interface Denied {
		Permission permission();

		World world();

		Server server();

		Cooldown cooldown();

		Recipient recipient();

		interface Permission {
			@Default("{@socialismus.messages.prefix}You <bad>may not write</bad> in <name>{chat}</name> chat.")
			Message missing(String chat);
		}

		interface World {
			@Default("{@socialismus.messages.prefix}The <name>{chat}</name> chat <bad>only works</bad> in <name>{worlds}</name>.")
			Message outside(String chat, String worlds);

			@Default("{@socialismus.messages.prefix}The <name>{chat}</name> chat does <bad>not work</bad> in <name>{world}</name>.")
			Message inside(String chat, String world);
		}

		interface Server {
			@Default("{@socialismus.messages.prefix}The <name>{chat}</name> chat <bad>only works</bad> on <name>{servers}</name>.")
			Message outside(String chat, String servers);

			@Default("{@socialismus.messages.prefix}The <name>{chat}</name> chat does <bad>not work</bad> on <name>{server}</name>.")
			Message inside(String chat, String server);
		}

		interface Cooldown {
			@Default("{@socialismus.messages.prefix}Wait <number>{remaining}</number> before you write in <name>{chat}</name> chat again.")
			Message waiting(String chat, String remaining);
		}

		/**
		 * What the sender of a message that reached nobody is told about the players it did not reach.
		 */
		interface Recipient {
			RecipientPermission permission();

			RecipientWorld world();

			RecipientServer server();

			RecipientNearby nearby();

			RecipientSame same();

			RecipientSees sees();

			RecipientLanguage language();

			RecipientPlaceholder placeholder();
		}

		interface RecipientPermission {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> who may read <name>{chat}</name> chat.")
			Message missing(String chat);

			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> who may read <name>{chat}</name> chat.")
			Message held(String chat);
		}

		interface RecipientWorld {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> in <name>{worlds}</name>.")
			Message outside(String worlds);

			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> outside <name>{world}</name>.")
			Message inside(String world);
		}

		interface RecipientServer {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> on <name>{servers}</name>.")
			Message outside(String servers);

			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> outside <name>{server}</name>.")
			Message inside(String server);
		}

		interface RecipientNearby {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> within <number>{blocks}</number> blocks.")
			Message outside(String blocks);
		}

		interface RecipientSame {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> in your <name>{place}</name>.")
			Message outside(String place);
		}

		interface RecipientSees {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> who can see you.")
			Message hidden();
		}

		interface RecipientLanguage {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad> who speaks <name>{languages}</name>.")
			Message outside(String languages);
		}

		interface RecipientPlaceholder {
			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad>.")
			Message mismatch();

			@Default("{@socialismus.messages.prefix}Your message <bad>reached nobody</bad>.")
			Message match();
		}
	}
}
