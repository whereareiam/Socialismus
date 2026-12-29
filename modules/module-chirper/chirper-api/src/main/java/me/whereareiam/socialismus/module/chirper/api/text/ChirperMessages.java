package me.whereareiam.socialismus.module.chirper.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Chirper's commands tell their senders, in {@code modules/chirper/languages/<language>.yml}. The
 * announcements themselves are written in {@code announcements.yml} and may pull in translated texts, such as
 * {@code {@chirper.vote}}, that admins add to this file.
 */
@Messages("chirper")
public interface ChirperMessages {
	Help help();

	@Default("{@socialismus.messages.prefix}There is <bad>no announcement</bad> called <name>{id}</name>.")
	Message noAnnouncementFound(String id);

	@Default("{@socialismus.messages.prefix}The announcement <name>{id}</name> was <good>sent</good>.")
	Message announcementBroadcasted(String id);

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
		@Default("Send an announcement to everyone it is for.")
		Message announce();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("ID")
		Message id();

		@Default("Simplify")
		Message simplified();
	}
}
