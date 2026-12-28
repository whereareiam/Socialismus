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
	@Default("{@socialismus.messages.prefix}There is <bad>no announcement</bad> called <name>{id}</name>.")
	Message noAnnouncementFound(String id);

	@Default("{@socialismus.messages.prefix}The announcement <name>{id}</name> was <good>sent</good>.")
	Message announcementBroadcasted(String id);
}
