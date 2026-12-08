package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * The texts every other text of Socialismus and its modules builds on, in {@code languages/<language>/messages.yml}.
 * Other texts pull them in as {@code {@messages.prefix}}.
 */
@Messages("messages")
public interface SocialismusMessages {
	@Default("<gold>ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ <dark_gray>| ")
	Message prefix();
}
