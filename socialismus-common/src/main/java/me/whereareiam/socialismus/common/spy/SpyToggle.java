package me.whereareiam.socialismus.common.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.common.text.SpyMessages;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.SpySubject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Changes what a member of staff watches, and tells them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SpyToggle {
	private final SpySubjects subjects;
	private final Watchers watchers;
	private final SpyMessages messages;
	private final ConditionTexts texts;

	/**
	 * Makes a player watch everything they may, or nothing when they watch any of it.
	 */
	void everything(@NotNull SocialismusPlayer player) {
		List<SpySubject> open = subjects.all().stream()
				.filter(bound -> bound.isOpenTo(player))
				.map(BoundSubject::getSubject)
				.toList();
		if (open.isEmpty()) {
			player.send(messages.nothing());
			return;
		}

		Watched before = watchers.of(player.getUniqueId());
		List<SpySubject> watched = open.stream().filter(subject -> before.watches(subject.id())).toList();
		boolean stops = !watched.isEmpty();

		Watched now = before;
		for (SpySubject subject : open)
			now = stops ? now.without(subject.id()) : now.with(subject.id(), List.of());
		watchers.set(player.getUniqueId(), now);

		player.send(stops ? messages.stopped(names(watched)) : messages.started(names(open)));
	}

	/**
	 * Makes a player watch a subject or one part of it, or stop. Who watches all of it and names a part watches only
	 * that from then on.
	 */
	void subject(@NotNull SocialismusPlayer player, @NotNull String id, @Nullable String detail) {
		Optional<BoundSubject> found = subjects.find(id);
		if (found.isEmpty()) {
			player.send(messages.unknown(id));
			return;
		}

		SpySubject subject = found.get().getSubject();
		if (!isOpen(player, found.get())) return;
		if (detail != null && !subject.knows(detail)) {
			player.send(messages.unknownDetail(detail, Value.nested(subject.name())));
			return;
		}

		Watched before = watchers.of(player.getUniqueId());
		boolean stops = before.watches(subject.id(), detail);
		watchers.set(player.getUniqueId(), stops ? stopping(before, subject.id(), detail) : starting(before, subject.id(), detail));

		Value name = name(subject, detail);
		player.send(stops ? messages.stopped(name) : messages.started(name));
	}

	private boolean isOpen(SocialismusPlayer player, BoundSubject bound) {
		Value name = Value.nested(bound.getSubject().name());
		if (!bound.isEnabled()) {
			player.send(messages.unavailable(name));
			return false;
		}

		Verdict verdict = bound.admits(player);
		if (verdict.passed()) return true;

		Optional<Display> reason = verdict instanceof Verdict.Failed failed
				? texts.denied(failed, "socialismus.spy", Map.of())
				: Optional.empty();
		if (reason.isPresent()) player.send(reason.get());
		else player.send(messages.refused(name));

		return false;
	}

	private Value name(SpySubject subject, @Nullable String detail) {
		Message name = subject.name();

		return Value.nested(detail == null ? name : messages.only(Value.nested(name), detail));
	}

	private static Watched starting(Watched before, String subject, @Nullable String detail) {
		if (detail == null) return before.with(subject, List.of());

		List<String> details = new ArrayList<>(before.subjects().getOrDefault(subject, List.of()));
		details.add(detail);

		return before.with(subject, details);
	}

	// Without its last part a subject is watched no longer, since no part means all of it.
	private static Watched stopping(Watched before, String subject, @Nullable String detail) {
		List<String> left = before.subjects().get(subject).stream().filter(each -> !each.equalsIgnoreCase(detail)).toList();

		return left.isEmpty() ? before.without(subject) : before.with(subject, left);
	}

	private static Value names(List<SpySubject> subjects) {
		List<Value> names = new ArrayList<>();
		for (SpySubject subject : subjects) {
			if (!names.isEmpty()) names.add(Value.text(", "));
			names.add(Value.nested(subject.name()));
		}

		return Value.joined(names);
	}
}
