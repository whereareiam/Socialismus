package me.whereareiam.socialismus.common.chat.worker.base;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.condition.ConditionTexts;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Tells a sender why their message reached nobody: the line of the chat's {@code reaches} that refused the most
 * players, the earlier line when two refused as many, worded as a chat words a recipient's refusal; or else
 * {@code socialismus.chat.nobody}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class NobodyNotice {
	private static final String PREFIX = "socialismus.chat";

	private final ConditionTexts texts;
	private final ChatMessages messages;

	/**
	 * Tells the sender why the message reached nobody.
	 *
	 * @param sender   the sender
	 * @param chat     the chat of the message
	 * @param refusals the refusals of the players the chat's {@code reaches} did not let through
	 */
	public void tell(SocialismusPlayer sender, Chat chat, List<Verdict.Failed> refusals) {
		Optional<Display> reason = mostCommon(refusals)
				.flatMap(refusal -> texts.denied(refusal, PREFIX, Map.of("chat", chat.getId())));

		if (reason.isPresent()) sender.send(reason.get());
		else sender.send(messages.nobody());
	}

	static Optional<Verdict.Failed> mostCommon(List<Verdict.Failed> refusals) {
		Map<String, List<Verdict.Failed>> byLine = refusals.stream()
				.collect(Collectors.groupingBy(Verdict.Failed::path, TreeMap::new, Collectors.toList()));

		// maxBy keeps the first of equals, and the lines come in the order of their paths.
		return byLine.values().stream()
				.max(Comparator.comparingInt(List::size))
				.map(List::getFirst);
	}
}
