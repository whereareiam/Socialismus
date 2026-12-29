package me.whereareiam.socialismus.module.dialogue.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Dialogue tells players, in {@code modules/dialogue/languages/<language>.yml}. Why its conditions
 * refused a player is under {@code dialogue.denied.}, for the sender or the recipient, before Socialismus's
 * {@code socialismus.conditions.denied.}.
 */
@Messages("dialogue")
public interface DialogueMessages {
	Help help();

	Messaging messaging();

	Unread unread();

	Control control();

	Spy spy();

	Denied denied();

	interface Messaging {
		@Default("{@socialismus.messages.prefix}<white>Recipient not found")
		Message noRecipient(String recipientName);

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is not online.")
		Message offline(String recipientName);

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is not online and can read your message when they return.")
		Message waiting(String recipientName);

		@Default("{@socialismus.messages.prefix}<white>Too many messages already wait for <gray>{recipientName}</gray>.")
		Message full(String recipientName);

		@Default("{@socialismus.messages.prefix}<white>Private messages do not work right now. Try again later.")
		Message failed();

		@Default("{@socialismus.messages.prefix}<white>You cannot send a message to yourself")
		Message samePlayer();

		@Default("{@socialismus.messages.prefix}<white>You cannot send a message to {recipientName}")
		Message notAllowed(String recipientName);

		Reply reply();

		ConversationMode conversationMode();
	}

	interface Reply {
		@Default("{@socialismus.messages.prefix}<white>You have no conversation to reply to.")
		Message noConversations();

		@Default({"{@socialismus.messages.prefix}<white>Your conversations are too old to reply to. Recent conversations:", "{conversations}"})
		Message noPartner(Value conversations);

		@Default("<gray>{index}. <white>{partner}")
		Message conversation(long index, String partner);
	}

	interface ConversationMode {
		@Default("{@socialismus.messages.prefix}<white>You now write to <gray>{recipientName}</gray> in chat; <gray>/message {recipientName}</gray> again to stop.")
		Message entered(String recipientName);

		@Default("{@socialismus.messages.prefix}<white>You no longer write to <gray>{recipientName}</gray> in chat.")
		Message left(String recipientName);

		@Default("{@socialismus.messages.prefix}<white>Write a message: <gray>/message <player> <message>")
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

		@Default("{@socialismus.messages.prefix}<white>You have no unread messages.")
		Message none();

		@Default("{@socialismus.messages.prefix}<white>You have no unread messages from <gray>{senderName}</gray>.")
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
		@Default("{@socialismus.messages.prefix}<white>You no longer receive private messages.")
		Message off();

		@Default("{@socialismus.messages.prefix}<white>You receive private messages again.")
		Message on();

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>does not receive private messages.")
		Message blocked(String recipientName);

		@Default("{@socialismus.messages.prefix}<white>Private messages cannot be turned off here.")
		Message unavailable();
	}

	interface Ignore {
		@Default("{@socialismus.messages.prefix}<white>You now ignore <gray>{ignoredName}</gray>.")
		Message added(String ignoredName);

		@Default("{@socialismus.messages.prefix}<white>You no longer ignore <gray>{ignoredName}</gray>.")
		Message removed(String ignoredName);

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>does not receive your private messages.")
		Message blocked(String recipientName);

		@Default("{@socialismus.messages.prefix}<gray>{ignoredName}</gray> <white>cannot be ignored.")
		Message exempt(String ignoredName);

		@Default("{@socialismus.messages.prefix}<white>Players cannot be ignored here.")
		Message unavailable();

		Listing list();
	}

	interface Listing {
		@Default({"{@socialismus.messages.prefix}<white>You ignore:", "{entries}"})
		Message header(Value entries);

		@Default("<gray>- <white>{ignoredName}")
		Message entry(String ignoredName);

		@Default("{@socialismus.messages.prefix}<white>You ignore nobody.")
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
		@Default("{@socialismus.messages.prefix}<white>Staff can read private messages.")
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
		@Default("{@socialismus.messages.prefix}<white>You may not send private messages.")
		Message missing();
	}

	interface SenderWorld {
		@Default("{@socialismus.messages.prefix}<white>Private messages only work in <gray>{worlds}</gray>.")
		Message outside(String worlds);

		@Default("{@socialismus.messages.prefix}<white>Private messages do not work in <gray>{world}</gray>.")
		Message inside(String world);
	}

	interface SenderServer {
		@Default("{@socialismus.messages.prefix}<white>Private messages only work on <gray>{servers}</gray>.")
		Message outside(String servers);

		@Default("{@socialismus.messages.prefix}<white>Private messages do not work on <gray>{server}</gray>.")
		Message inside(String server);
	}

	interface Recipient {
		RecipientPermission permission();

		RecipientWorld world();

		RecipientServer server();
	}

	interface RecipientPermission {
		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>may not receive private messages.")
		Message missing(String recipientName);
	}

	interface RecipientWorld {
		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is in <gray>{world}</gray>, which private messages do not reach.")
		Message outside(String recipientName, String world);

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is in <gray>{world}</gray>, which private messages do not reach.")
		Message inside(String recipientName, String world);
	}

	interface RecipientServer {
		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is on <gray>{server}</gray>, which private messages do not reach.")
		Message outside(String recipientName, String server);

		@Default("{@socialismus.messages.prefix}<gray>{recipientName}</gray> <white>is on <gray>{server}</gray>, which private messages do not reach.")
		Message inside(String recipientName, String server);
	}

	/**
	 * What the help says of the commands and their arguments. The commands' definitions refer to these texts.
	 */
	interface Help {
		Descriptions descriptions();

		Arguments arguments();
	}

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("Send a private message.")
		Message message();

		@Default("Reply to the last private message.")
		Message reply();

		@Default("Turn private messages off or back on.")
		Message toggle();

		@Default("Ignore a player, stop ignoring them, or list whom you ignore.")
		Message ignore();

		@Default("See who wrote to you while you were away, or read what a player wrote.")
		Message unread();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Player")
		Message recipient();
	}
}
