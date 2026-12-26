package me.whereareiam.socialismus.common.chat.broadcast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class ChatBroadcastPolicy {
	/**
	 * Whether Socialismus sends the message itself, because no chat event of this server carries it.
	 */
	public boolean allows(FormattedChatMessage msg) {
		return !msg.isVanillaSending();
	}
}
