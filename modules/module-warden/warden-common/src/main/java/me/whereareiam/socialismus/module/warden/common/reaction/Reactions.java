package me.whereareiam.socialismus.module.warden.common.reaction;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.chat.history.HistorySelection;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.rule.Notices;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import me.whereareiam.socialismus.module.warden.api.type.Outcome;
import me.whereareiam.socialismus.service.PlayerCommands;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Does what follows when a text breaks rules: the strictest outcome happens to it, its writer is told, the staff gets
 * one notice, and the console runs the commands of every rule it broke.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Reactions {
	private static final String MASK = "***";

	private final PlayerCommands commands;
	private final StaffNotices staff;
	private final ChatHistoryService history;
	private final WardenMessages messages;
	private final Provider<WardenSettings> settings;

	/**
	 * Reacts to a text before it is sent.
	 *
	 * @param writing the text
	 * @param broken  the rules it broke, at least one
	 */
	public void react(@NotNull Writing writing, @NotNull List<Broken> broken) {
		// Read before the text is censored, so the staff sees what was written.
		String text = writing.text();
		Outcome outcome = strictest(broken);
		if (outcome == Outcome.CENSOR && !censor(writing, broken)) outcome = Outcome.REFUSE;

		Optional<Display> words = words(writing, broken);
		if (outcome == Outcome.REFUSE) refuse(writing, words);
		else words.filter(display -> !display.isEmpty()).ifPresent(writing.sender()::send);

		tellStaff(writing, text, broken);
		runCommands(writing, broken);
	}

	/**
	 * Reacts to a text that was sent before a check had its answer: one that would have been refused is taken out of
	 * the chat, where it was written there.
	 *
	 * @param writing the text
	 * @param text    what was written
	 * @param broken  the rule it broke
	 */
	public void reactLate(@NotNull Writing writing, @NotNull String text, @NotNull Broken broken) {
		List<Broken> alone = List.of(broken);
		Outcome outcome = strictest(alone);
		boolean removed = outcome == Outcome.REFUSE && writing.in(ChatMessage.PLACE)
				.map(message -> history.remove(HistorySelection.message(message.getId())) > 0)
				.orElse(false);

		Optional<Display> words = words(writing, alone);
		if (words.isEmpty() && removed) writing.sender().send(messages.removed());
		words.filter(display -> !display.isEmpty()).ifPresent(writing.sender()::send);

		tellStaff(writing, text, alone);
		runCommands(writing, alone);
	}

	private boolean censor(Writing writing, List<Broken> broken) {
		String mask = settings.get().getCensor();
		List<Detection.Part> parts = broken.stream()
				.filter(each -> outcome(each) == Outcome.CENSOR)
				.flatMap(each -> each.getParts().stream())
				.toList();

		return !parts.isEmpty() && Censor.apply(writing, parts, mask == null ? MASK : mask);
	}

	private void refuse(Writing writing, Optional<Display> words) {
		if (words.isEmpty()) {
			writing.refuse(messages.refused());
			return;
		}

		if (words.get().isEmpty()) writing.refuse();
		else writing.refuse(words.get());
	}

	// The writer reads the words of one rule: the first of the strictest that has some.
	private static Optional<Display> words(Writing writing, List<Broken> broken) {
		Outcome strictest = strictest(broken);

		return broken.stream()
				.filter(each -> outcome(each) == strictest)
				.filter(each -> notices(each).map(Notices::getSender).isPresent())
				.findFirst()
				.map(each -> notices(each).orElseThrow().getSender()
						.with("player", writing.sender().getUsername())
						.with("rule", each.getRule().getId()));
	}

	private void tellStaff(Writing writing, String text, List<Broken> broken) {
		String place = writing.getPlace().getName() + writing.channel().map(channel -> " " + channel).orElse("");
		broken.stream()
				.filter(each -> notices(each).map(Notices::getStaff).filter(display -> !display.isEmpty()).isPresent())
				.findFirst()
				.ifPresent(wording -> staff.tell(StaffNotice.builder()
						.player(writing.sender().getUsername())
						.rules(broken.stream().map(each -> each.getRule().getId()).toList())
						.place(place)
						.message(writing.getPlace().isConfidential() ? null : text)
						.wordedBy(wording.getRule().getId())
						.step(wording.getStep())
						.build()));
	}

	private void runCommands(Writing writing, List<Broken> broken) {
		for (Broken each : broken) {
			List<String> written = each.reaction().getCommands();
			if (written == null) continue;

			String rule = each.getRule().getId();
			commands.run("rules." + rule, written, writing.sender().getUsername(), Map.of("rule", rule));
		}
	}

	private static Outcome strictest(List<Broken> broken) {
		return broken.stream().map(Reactions::outcome).max(Comparator.naturalOrder()).orElseThrow();
	}

	private static Outcome outcome(Broken broken) {
		Reaction reaction = broken.reaction();

		return reaction.getOutcome() == null ? Outcome.REFUSE : reaction.getOutcome();
	}

	private static Optional<Notices> notices(Broken broken) {
		return Optional.ofNullable(broken.reaction().getNotify());
	}
}
