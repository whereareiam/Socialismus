package me.whereareiam.socialismus.module.chatter.common.chat;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.event.chat.ChatHeldBackEvent;
import me.whereareiam.socialismus.event.chat.history.MessageRemovedEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.model.Question;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.common.answer.Answer;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerWriter;
import me.whereareiam.socialismus.module.chatter.common.answer.RemoteAnswers;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.service.Scheduler;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Answers the questions {@link QuestionReader} found, a moment after they went out. A question that did not go out, or
 * that was taken out of the chat before its answer came, such as by a moderation plugin, gets none.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChatAnswers implements EventListener {
	/**
	 * The name Chatter's tasks are scheduled under.
	 */
	public static final String TASKS = "chatter";

	private final ChatterRules rules;
	private final AnswerWriter writer;
	private final AnswerDelivery delivery;
	private final RemoteAnswers remote;
	private final Scheduler scheduler;
	private final Provider<ChatterSettings> settings;
	private final Set<Integer> waiting = ConcurrentHashMap.newKeySet();

	/**
	 * Lets a question that reaches nobody else go out, since Chatter answers it.
	 */
	@SocialisticEvent
	public void onHeldBack(ChatHeldBackEvent event) {
		if (event.getChatMessage().getAttribute(QuestionReader.RULE).isPresent()) event.setCancelled(true);
	}

	@SocialisticEvent(EventOrder.HIGHEST)
	public void onBroadcast(ChatBroadcastEvent event) {
		FormattedChatMessage message = event.getChatMessage();
		if (event.isCancelled() || message == null || message.isCancelled()) return;

		message.getAttribute(QuestionReader.RULE).ifPresent(rule -> {
			waiting.add(message.getId());
			scheduler.schedule(DelayedRunnableTask.builder()
					.module(TASKS)
					.delay(delay().toMillis())
					.runnable(() -> answer(message, rule))
					.build());
		});
	}

	@SocialisticEvent
	public void onRemoved(MessageRemovedEvent event) {
		waiting.remove(event.getChatMessage().getId());
	}

	private void answer(FormattedChatMessage message, String id) {
		if (!waiting.contains(message.getId())) return;

		// A reload may have taken the rule away meanwhile.
		AnswerRule rule = rules.rule(id).orElse(null);
		if (rule == null) {
			waiting.remove(message.getId());
			return;
		}

		String text = PlainTextComponentSerializer.plainText().serialize(message.getContent());
		writer.write(rule, new Question(message.getSender(), text, id)).thenAccept(answer -> {
			if (waiting.remove(message.getId())) answer.ifPresent(written -> give(message, written));
		});
	}

	private void give(FormattedChatMessage message, Answer answer) {
		boolean everyone = answer.getRule().getAudience() == AnswerAudience.CHAT;
		delivery.show(answer, everyone ? message.getRecipients() : List.of(message.getSender()));
		delivery.runCommands(answer);

		if (everyone && answer.display().isPresent()) remote.publish(message.getId(), answer);
	}

	private Duration delay() {
		Duration delay = settings.get().getDelay();

		return delay == null || delay.isNegative() ? Duration.ZERO : delay;
	}
}
