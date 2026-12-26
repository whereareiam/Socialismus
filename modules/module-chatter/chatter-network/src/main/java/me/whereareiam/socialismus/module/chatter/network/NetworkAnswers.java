package me.whereareiam.socialismus.module.chatter.network;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.common.answer.Answer;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.RemoteAnswers;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.model.Origin;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedChannel;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import org.jetbrains.annotations.NotNull;

/**
 * Shows answers to the players of other nodes who received the question. The commands of an answer run only where the
 * question was asked.
 */
public final class NetworkAnswers implements RemoteAnswers.Publisher {
	static final String CHANNEL = "chatter:answers";

	private final ReplicatedChannel<AnswerRecord> channel;
	private final ChatterRules rules;
	private final AnswerDelivery delivery;
	private final ChatHistoryContainerService history;
	private volatile boolean closed;

	public NetworkAnswers(
			@NotNull NetworkService network,
			@NotNull ChatterRules rules,
			@NotNull AnswerDelivery delivery,
			@NotNull ChatHistoryContainerService history
	) {
		this.channel = network.replication().channel(CHANNEL, AnswerRecord.class);
		this.rules = rules;
		this.delivery = delivery;
		this.history = history;

		channel.subscribe(this::receive);
	}

	@Override
	public void publish(int message, @NotNull Answer answer) {
		channel.publish(new AnswerRecord(message, answer.getRule().getId(), answer.getAsker(), answer.getText()));
	}

	/**
	 * Stops taking records, once Chatter leaves the network.
	 */
	public void close() {
		closed = true;
	}

	private void receive(AnswerRecord record, Origin origin) {
		if (closed || record.getRule() == null || record.getAsker() == null) return;

		FormattedChatMessage question = history.getMessage(record.getMessage()).orElse(null);
		if (question == null) return;

		AnswerRule rule = rules.rule(record.getRule()).orElse(null);
		if (rule == null) {
			Logger.debug("Ignoring the answer %s from %s, which this node does not have", record.getRule(), origin);
			return;
		}

		delivery.show(new Answer(rule, record.getAsker(), record.getText()), question.getRecipients());
	}
}
