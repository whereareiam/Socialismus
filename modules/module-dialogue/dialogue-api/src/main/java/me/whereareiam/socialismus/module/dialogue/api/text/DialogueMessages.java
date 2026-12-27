package me.whereareiam.socialismus.module.dialogue.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Dialogue tells players, in {@code modules/dialogue/languages/<language>.yml}. Why its conditions
 * refused a player is under {@code dialogue.denied.}, for the sender or the recipient, before Socialismus's
 * {@code conditions.denied.}.
 */
@Messages("dialogue")
public interface DialogueMessages {
	Messaging messaging();

	Unread unread();

	Control control();

	Spy spy();

	Denied denied();

	interface Messaging {
		@Default("{@messages.prefix}<white>Recipient not found")
		Message noRecipient(String recipientName);

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is not online.")
		Message offline(String recipientName);

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is not online and can read your message when they return.")
		Message waiting(String recipientName);

		@Default("{@messages.prefix}<white>Too many messages already wait for <gray>{recipientName}</gray>.")
		Message full(String recipientName);

		@Default("{@messages.prefix}<white>Private messages do not work right now. Try again later.")
		Message failed();

		@Default("{@messages.prefix}<white>You cannot send a message to yourself")
		Message samePlayer();

		@Default("{@messages.prefix}<white>You cannot send a message to {recipientName}")
		Message notAllowed(String recipientName);

		Reply reply();

		ConversationMode conversationMode();
	}

	interface Reply {
		@Default("{@messages.prefix}<white>You have no conversation to reply to.")
		Message noConversations();

		@Default({"{@messages.prefix}<white>Your conversations are too old to reply to. Recent conversations:", "{conversations}"})
		Message noPartner(Value conversations);

		@Default("<gray>{index}. <white>{partner}")
		Message conversation(long index, String partner);
	}

	interface ConversationMode {
		@Default("{@messages.prefix}<white>You now write to <gray>{recipientName}</gray> in chat; <gray>/message {recipientName}</gray> again to stop.")
		Message entered(String recipientName);

		@Default("{@messages.prefix}<white>You no longer write to <gray>{recipientName}</gray> in chat.")
		Message left(String recipientName);

		@Default("{@messages.prefix}<white>Write a message: <gray>/message <player> <message>")
		Message unavailable();
	}

	/**
	 * What was written to a player while they were away.
	 */
	interface Unread {
		/**
		 * The line a player reads after they joined; {@code senders} are {@link #sender} for each who wrote, joined by
		 * {@link #separator}, and {@link #more} when they are many.
		 */
		@Default("<gold><bold>PM</bold> <dark_gray>| <white>{total} unread from {senders}")
		Message summary(long total, Value senders);

		/**
		 * One who wrote; clicking the name shows their messages.
		 */
		@Default("{name} <gray>{count}")
		Message sender(Value name, long count);

		@Default("<green>{senderName}")
		Message name(String senderName);

		@Default("<gray>, ")
		Message separator();

		/**
		 * Stands for those who wrote and are not named; clicking it names everyone.
		 */
		@Default("<gray> and {count} more")
		Message more(long count);

		/**
		 * A message that waited: how it looks in its format, and how old it is.
		 */
		@Default("{message} <dark_gray>{age}")
		Message message(Value message, Value age);

		@Default("{@messages.prefix}<white>You have no unread messages.")
		Message none();

		@Default("{@messages.prefix}<white>You have no unread messages from <gray>{senderName}</gray>.")
		Message noneFrom(String senderName);

		Age age();
	}

	/**
	 * How long ago a message was sent.
	 */
	interface Age {
		@Default("just now")
		Message now();

		@Default("{count} min ago")
		Message minutes(long count);

		@Default("{count} h ago")
		Message hours(long count);

		@Default("{count} d ago")
		Message days(long count);
	}

	interface Control {
		Toggle toggle();

		Ignore ignore();
	}

	interface Toggle {
		@Default("{@messages.prefix}<white>You no longer receive private messages.")
		Message off();

		@Default("{@messages.prefix}<white>You receive private messages again.")
		Message on();

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>does not receive private messages.")
		Message blocked(String recipientName);

		@Default("{@messages.prefix}<white>Private messages cannot be turned off here.")
		Message unavailable();
	}

	interface Ignore {
		@Default("{@messages.prefix}<white>You now ignore <gray>{ignoredName}</gray>.")
		Message added(String ignoredName);

		@Default("{@messages.prefix}<white>You no longer ignore <gray>{ignoredName}</gray>.")
		Message removed(String ignoredName);

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>does not receive your private messages.")
		Message blocked(String recipientName);

		@Default("{@messages.prefix}<gray>{ignoredName}</gray> <white>cannot be ignored.")
		Message exempt(String ignoredName);

		@Default("{@messages.prefix}<white>Players cannot be ignored here.")
		Message unavailable();

		Listing list();
	}

	interface Listing {
		@Default({"{@messages.prefix}<white>You ignore:", "{entries}"})
		Message header(Value entries);

		@Default("<gray>- <white>{ignoredName}")
		Message entry(String ignoredName);

		@Default("{@messages.prefix}<white>You ignore nobody.")
		Message empty();
	}

	/**
	 * Staff reading private messages.
	 */
	interface Spy {
		/**
		 * What {@code /socialspy} calls them.
		 */
		@Default("private messages")
		Message name();

		/**
		 * What those who write and receive them are told.
		 */
		@Default("{@messages.prefix}<white>Staff can read private messages.")
		Message notice();
	}

	/**
	 * Why Dialogue's conditions refused a player, by the part the condition was about.
	 */
	interface Denied {
		Sender sender();

		Recipient recipient();
	}

	interface Sender {
		SenderPermission permission();

		SenderWorld world();

		SenderServer server();
	}

	interface SenderPermission {
		@Default("{@messages.prefix}<white>You may not send private messages.")
		Message missing();
	}

	interface SenderWorld {
		@Default("{@messages.prefix}<white>Private messages only work in <gray>{worlds}</gray>.")
		Message outside(String worlds);

		@Default("{@messages.prefix}<white>Private messages do not work in <gray>{world}</gray>.")
		Message inside(String world);
	}

	interface SenderServer {
		@Default("{@messages.prefix}<white>Private messages only work on <gray>{servers}</gray>.")
		Message outside(String servers);

		@Default("{@messages.prefix}<white>Private messages do not work on <gray>{server}</gray>.")
		Message inside(String server);
	}

	interface Recipient {
		RecipientPermission permission();

		RecipientWorld world();

		RecipientServer server();
	}

	interface RecipientPermission {
		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>may not receive private messages.")
		Message missing(String recipientName);
	}

	interface RecipientWorld {
		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is in <gray>{world}</gray>, which private messages do not reach.")
		Message outside(String recipientName, String world);

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is in <gray>{world}</gray>, which private messages do not reach.")
		Message inside(String recipientName, String world);
	}

	interface RecipientServer {
		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is on <gray>{server}</gray>, which private messages do not reach.")
		Message outside(String recipientName, String server);

		@Default("{@messages.prefix}<gray>{recipientName}</gray> <white>is on <gray>{server}</gray>, which private messages do not reach.")
		Message inside(String recipientName, String server);
	}
}
