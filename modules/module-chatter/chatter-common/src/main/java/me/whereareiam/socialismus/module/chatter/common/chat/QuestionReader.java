package me.whereareiam.socialismus.module.chatter.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.attribute.AttributeKey;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.chatter.common.rule.RuleBook;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import org.jetbrains.annotations.NotNull;

/**
 * Finds the rule that answers a chat message once its chat is chosen, and marks the message with it, so it is answered
 * when it goes out. A rule that hides its question leaves the message to its sender. Only messages of players this
 * server hosts are read; one relayed from another server is answered there.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class QuestionReader {
	/**
	 * Where questions are read among the chat workers: after the chat (50) and its players (75) are known, before
	 * the text goes through Writings (90), where Mentionator tags players, and the recipients are chosen (100), so a
	 * hidden question tags nobody.
	 */
	public static final int PRIORITY = 80;

	/**
	 * The id of the rule that answers a message.
	 */
	static final AttributeKey<String> RULE = AttributeKey.create("chatter", "rule", String.class);

	private final ChatterRules rules;
	private final WorkerProcessor<ChatMessage> workers;
	private final Worker<ChatMessage> worker = new Worker<>(this::read, PRIORITY, true, false);

	/**
	 * Starts reading the messages written on this server.
	 */
	public void start() {
		workers.addWorker(worker);
	}

	/**
	 * Stops reading.
	 */
	public void stop() {
		workers.removeWorker(worker);
	}

	/**
	 * Reads a message.
	 *
	 * @param message the message, its chat chosen
	 * @return the message, marked when a rule answers it
	 */
	public @NotNull ChatMessage read(@NotNull ChatMessage message) {
		if (message.isCancelled() || !message.getSender().isHostedHere()) return message;
		if (message.getChat() == null || message.getContent() == null) return message;

		RuleBook.Search search = rules.search(message);
		if (search.rule() == null || search.verdict() == null) return message;

		message.setAttribute(RULE, search.rule().getId());
		Recordings.of(message).add(search.verdict());
		if (search.rule().getQuestion() == QuestionVisibility.HIDE) message.setSenderOnly(true);

		return message;
	}
}
