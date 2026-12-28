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
	@Default("{@socialismus.messages.prefix}<white>No chat matching criteria found.")
	Message noChatMatch();

	@Default("{@socialismus.messages.prefix}<white>No format matching criteria found.")
	Message noFormatMatch();

	@Default("{@socialismus.messages.prefix}<white>No fallback chat found.")
	Message noFallbackChat();

	@Default("{@socialismus.messages.prefix}<white>You need to write a message.")
	Message emptyMessage();

	@Default("{@socialismus.messages.prefix}<white>Nobody received your message.")
	Message nobody();

	/**
	 * What a player is told when their text was not sent because checking it failed.
	 */
	@Default("{@socialismus.messages.prefix}<white>Your message could not be checked, so it was not sent.")
	Message unchecked();

	/**
	 * The button beside a chat line that removes it, for players who may clear chat history.
	 */
	@Default("<gray>[<red>X</red>]</gray> ")
	Message clearButton();

	@Default("{@socialismus.messages.prefix}<white>Nobody within <gray>{blocks}</gray> blocks heard your shout.")
	Message shoutUnheard(String blocks);

	@Default("{@socialismus.messages.prefix}<white>Join a town to write in <gray>{chat}</gray> chat.")
	Message townNeeded(String chat);

	Toggle toggle();

	Switched switched();

	Denied denied();

	/**
	 * What a player who turns a chat off or on is told.
	 */
	interface Toggle {
		@Default("{@socialismus.messages.prefix}<white>You no longer see <gray>{chat}</gray> chat.")
		Message off(String chat);

		@Default("{@socialismus.messages.prefix}<white>You see <gray>{chat}</gray> chat again.")
		Message on(String chat);

		@Default("{@socialismus.messages.prefix}<gray>{chat}</gray> <white>chat cannot be turned off.")
		Message notToggleable(String chat);

		@Default("{@socialismus.messages.prefix}<white>There is no chat <gray>{chat}</gray>.")
		Message unknown(String chat);

		@Default("{@socialismus.messages.prefix}<white>Chats cannot be turned off here.")
		Message unavailable();
	}

	/**
	 * What a player is told whose chat a chat's command, such as {@code /staff}, switches there or back.
	 */
	interface Switched {
		@Default("{@socialismus.messages.prefix}<white>You now write in <gray>{chat}</gray> chat; <gray>{command}</gray> again to stop.")
		Message on(String chat, String command);

		@Default("{@socialismus.messages.prefix}<white>You no longer write in <gray>{chat}</gray> chat.")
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
			@Default("{@socialismus.messages.prefix}<white>You may not write in <gray>{chat}</gray> chat.</white>")
			Message missing(String chat);
		}

		interface World {
			@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat only works in <gray>{worlds}</gray>.</white>")
			Message outside(String chat, String worlds);

			@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat does not work in <gray>{world}</gray>.</white>")
			Message inside(String chat, String world);
		}

		interface Server {
			@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat only works on <gray>{servers}</gray>.</white>")
			Message outside(String chat, String servers);

			@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat does not work on <gray>{server}</gray>.</white>")
			Message inside(String chat, String server);
		}

		interface Cooldown {
			@Default("{@socialismus.messages.prefix}<white>Wait <gray>{remaining}</gray> before writing in <gray>{chat}</gray> chat again.</white>")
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
			@Default("{@socialismus.messages.prefix}<white>Nobody who may read <gray>{chat}</gray> chat received your message.</white>")
			Message missing(String chat);

			@Default("{@socialismus.messages.prefix}<white>Nobody who may read <gray>{chat}</gray> chat received your message.</white>")
			Message held(String chat);
		}

		interface RecipientWorld {
			@Default("{@socialismus.messages.prefix}<white>Nobody in <gray>{worlds}</gray> received your message.</white>")
			Message outside(String worlds);

			@Default("{@socialismus.messages.prefix}<white>Nobody outside <gray>{world}</gray> received your message.</white>")
			Message inside(String world);
		}

		interface RecipientServer {
			@Default("{@socialismus.messages.prefix}<white>Nobody on <gray>{servers}</gray> received your message.</white>")
			Message outside(String servers);

			@Default("{@socialismus.messages.prefix}<white>Nobody outside <gray>{server}</gray> received your message.</white>")
			Message inside(String server);
		}

		interface RecipientNearby {
			@Default("{@socialismus.messages.prefix}<white>No one within <gray>{blocks}</gray> blocks heard you.</white>")
			Message outside(String blocks);
		}

		interface RecipientSame {
			@Default("{@socialismus.messages.prefix}<white>No one in your <gray>{place}</gray> heard you.</white>")
			Message outside(String place);
		}

		interface RecipientSees {
			@Default("{@socialismus.messages.prefix}<white>Nobody who can see you received your message.</white>")
			Message hidden();
		}

		interface RecipientLanguage {
			@Default("{@socialismus.messages.prefix}<white>No one who speaks <gray>{languages}</gray> received your message.</white>")
			Message outside(String languages);
		}

		interface RecipientPlaceholder {
			@Default("{@socialismus.messages.prefix}<white>Nobody received your message.</white>")
			Message mismatch();

			@Default("{@socialismus.messages.prefix}<white>Nobody received your message.</white>")
			Message match();
		}
	}
}
