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
	@Default("{@socialismus.messages.prefix}<white>Announcement with id <red>{id}<white> not found.")
	Message noAnnouncementFound(String id);

	@Default("{@socialismus.messages.prefix}<white>Announcement <red>{id}<white> has been broadcasted.")
	Message announcementBroadcasted(String id);
}
