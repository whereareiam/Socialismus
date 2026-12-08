package me.whereareiam.socialismus.module.dialogue.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Dialogue tells players, in {@code modules/dialogue/languages/<language>/dialogue.yml}. Why its conditions
 * refused a player is under {@code dialogue.denied.}, for the sender or the recipient, before Socialismus's
 * {@code conditions.denied.}.
 */
@Messages("dialogue")
public interface DialogueMessages {
	Messaging messaging();

	Control control();

	Moderation moderation();

	Denied denied();

	interface Messaging {
		@Default("{@messages.prefix}<white>Recipient not found")
		Message noRecipient(String recipientName);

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

		@Default("{@messages.prefix}<white>{partner} is no longer online.")
		Message partnerOffline(String partner);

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

	interface Moderation {
		Spy spy();
	}

	interface Spy {
		@Default("{@messages.prefix}<white>You now see the private messages of others.")
		Message on();

		@Default("{@messages.prefix}<white>You no longer see the private messages of others.")
		Message off();

		@Default("{@messages.prefix}<white>Private messages cannot be seen by others here.")
		Message unavailable();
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
