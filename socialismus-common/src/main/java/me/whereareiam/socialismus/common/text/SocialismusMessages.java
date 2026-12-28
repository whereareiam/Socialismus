package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * The texts every other text of Socialismus and its modules builds on, in {@code languages/<language>/socialismus/messages.yml}.
 * Other texts pull them in as {@code {@socialismus.messages.prefix}}.
 */
@Messages("socialismus.messages")
public interface SocialismusMessages {
	@Default("<topic>ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ</topic> <bar>|</bar> <text>")
	Message prefix();
}
