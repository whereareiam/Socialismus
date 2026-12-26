package me.whereareiam.socialismus.module.essentials.common.feature;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.essentials.api.feature.Features;
import me.whereareiam.socialismus.module.essentials.api.text.EssentialsMessages;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import org.jetbrains.annotations.NotNull;

/**
 * What the commands about a chat share: whether they can run.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChatCommands {
	private final Provider<Features> features;
	private final ChatContainerService chats;
	private final EssentialsMessages messages;

	/**
	 * Returns whether a command of a feature can run on a chat, and tells the sender when it cannot.
	 *
	 * @param sender  who ran it
	 * @param feature the feature's id
	 * @param chat    the chat's id as the sender typed it
	 * @return whether the feature runs and the chat exists
	 */
	public boolean accepts(@NotNull SocialismusSender sender, @NotNull String feature, @NotNull String chat) {
		if (!features.get().isRunning(feature)) {
			sender.send(messages.features().unavailable(feature));
			return false;
		}
		if (!chats.hasChat(chat)) {
			sender.send(messages.unknownChat(chat));
			return false;
		}

		return true;
	}
}
