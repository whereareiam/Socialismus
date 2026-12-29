package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What the help says of Socialismus's commands, in {@code languages/<language>/socialismus/help.yml}. The commands'
 * definitions refer to these texts, and modules to the names of the arguments several of them have. How a page of help
 * is laid out is Commandant's, {@code command.help.*}, and its title {@code socialismus.commands.help.host}.
 */
@Messages("socialismus.help")
public interface HelpMessages {
	Descriptions descriptions();

	Arguments arguments();

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("See the commands you may use.")
		Message help();

		@Default("See the versions of the server, Socialismus and its modules.")
		Message debug();

		@Default("Read the configuration again.")
		Message reload();

		@Default("Take messages out of the chat.")
		Message clear();

		@Default("Turn a chat off for yourself, or back on.")
		Message toggle();

		@Default("Read what others write that does not reach you, or stop.")
		Message spy();

		@Default("Write in this chat, or switch your chat there and back.")
		Message chat();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Page")
		Message page();

		@Default("Chat")
		Message chat();

		@Default("Player")
		Message player();

		@Default("Message")
		Message message();

		@Default("Context")
		Message context();

		@Default("Subject")
		Message subject();

		@Default("Detail")
		Message detail();
	}
}
