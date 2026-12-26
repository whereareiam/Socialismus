package me.whereareiam.socialismus.module.chatter.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.ChatterService;
import me.whereareiam.socialismus.module.chatter.api.model.Question;
import me.whereareiam.socialismus.module.chatter.api.text.ChatterMessages;
import me.whereareiam.socialismus.module.chatter.common.answer.Answer;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerWriter;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.chatter.common.rule.RuleBook;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultChatterService implements ChatterService {
	private static final String DENIED = "chatter.denied";

	private final ChatterRules rules;
	private final AnswerWriter writer;
	private final AnswerDelivery delivery;
	private final ChatterMessages messages;
	private final ConditionTexts conditionTexts;

	@Override
	public void ask(@NotNull SocialismusPlayer asker, @NotNull String question) {
		ChatMessage message = ChatMessage.builder()
				.sender(asker)
				.recipients(List.of(asker))
				.content(Component.text(question))
				.build();

		RuleBook.Search search = rules.search(message);
		if (search.rule() == null || search.verdict() == null) {
			refuse(asker, search.refusal());
			return;
		}

		// Nothing can stop the question any more, so it counts at once.
		Recordings.of(message).add(search.verdict());
		Recordings.of(message).record();
		writer.write(search.rule(), new Question(asker, question, search.rule().getId()))
				.thenAccept(answer -> give(asker, answer));
	}

	private void give(SocialismusPlayer asker, Optional<Answer> answer) {
		if (answer.isEmpty()) {
			asker.send(messages.unknown());
			return;
		}

		delivery.show(answer.get(), List.of(asker));
		delivery.runCommands(answer.get());
	}

	private void refuse(SocialismusPlayer asker, Verdict.Failed refusal) {
		Optional<Display> denied = refusal == null ? Optional.empty() : conditionTexts.denied(refusal, DENIED, Map.of());
		if (denied.isPresent()) asker.send(denied.get());
		else asker.send(messages.unknown());
	}
}
