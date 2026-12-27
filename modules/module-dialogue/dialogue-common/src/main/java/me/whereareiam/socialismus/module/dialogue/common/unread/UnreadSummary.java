package me.whereareiam.socialismus.module.dialogue.common.unread;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.UnreadConversation;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.CommandLines;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Words who wrote to a player while they were away and how much, in one line whose names show the messages on a click.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class UnreadSummary {
	/**
	 * How many are named in the line shown on join; the rest are counted.
	 */
	static final int NAMED_ON_JOIN = 5;

	private static final String COMMAND = "unread";

	private final DialogueMessages messages;
	private final CommandLines commands;

	/**
	 * Words the line shown on join, which stays short.
	 *
	 * @param unread the conversations, at least one
	 * @return the line
	 */
	public @NotNull Message onJoin(@NotNull List<UnreadConversation> unread) {
		return worded(unread, NAMED_ON_JOIN);
	}

	/**
	 * Words a line that names everyone.
	 *
	 * @param unread the conversations, at least one
	 * @return the line
	 */
	public @NotNull Message everyone(@NotNull List<UnreadConversation> unread) {
		return worded(unread, unread.size());
	}

	private Message worded(List<UnreadConversation> unread, int limit) {
		DialogueMessages.Unread texts = messages.unread();
		List<Value> senders = new ArrayList<>();
		for (UnreadConversation conversation : unread.subList(0, Math.min(limit, unread.size()))) {
			String name = conversation.getPartner().getName();
			if (!senders.isEmpty()) senders.add(Value.nested(texts.separator()));
			senders.add(Value.nested(texts.sender(commands.button(texts.name(name), COMMAND, name), conversation.getMessages().size())));
		}
		if (unread.size() > limit) senders.add(commands.button(texts.more(unread.size() - limit), COMMAND));

		long total = unread.stream().mapToLong(conversation -> conversation.getMessages().size()).sum();

		return texts.summary(total, Value.joined(senders));
	}
}
