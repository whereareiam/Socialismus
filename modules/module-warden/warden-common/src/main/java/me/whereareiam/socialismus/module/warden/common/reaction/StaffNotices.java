package me.whereareiam.socialismus.module.warden.common.reaction;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.rule.Notices;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import me.whereareiam.socialismus.module.warden.common.rule.RuleBook;
import me.whereareiam.socialismus.module.warden.common.rule.WardenRules;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tells the staff of broken rules, on this server and, while SocialismusNetwork is installed, on every other.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class StaffNotices {
	private final WardenRules rules;
	private final PlayerRegistry players;
	private final TextService texts;
	private final WardenMessages messages;
	private final Provider<WardenSettings> settings;
	private final Clock clock;

	private final Map<String, Instant> told = new HashMap<>();
	private volatile Publisher publisher;

	/**
	 * Sends notices through a publisher too from now on, or only shows them here.
	 *
	 * @param publisher the publisher, {@code null} for none
	 */
	public void use(@Nullable Publisher publisher) {
		this.publisher = publisher;
	}

	/**
	 * Tells the staff everywhere, unless they were told of the same player and rules within {@code noticePause}.
	 *
	 * @param notice the notice
	 */
	public void tell(@NotNull StaffNotice notice) {
		if (isPaused(notice)) return;

		show(notice);
		Publisher current = publisher;
		if (current != null) current.publish(notice);
	}

	/**
	 * Tells the staff on this server, in the words of its own rule.
	 *
	 * @param notice the notice
	 */
	public void show(@NotNull StaffNotice notice) {
		RuleBook book = rules.book();
		Optional<Display> words = book.rule(notice.getWordedBy())
				.map(rule -> rule.reaction(notice.getStep()).getNotify())
				.map(Notices::getStaff);
		if (words.isEmpty()) return;

		List<SocialismusPlayer> staff = players.getPlayers().stream()
				.filter(SocialismusPlayer::isHostedHere)
				.filter(book::isStaff)
				.toList();
		texts.messenger().send(staff, filled(words.get(), notice));
	}

	private Display filled(Display words, StaffNotice notice) {
		return words
				.with("player", notice.getPlayer())
				.with("rules", String.join(", ", notice.getRules()))
				.with("place", notice.getPlace())
				.with("message", notice.getMessage() == null ? Value.nested(messages.hidden()) : Value.text(notice.getMessage()));
	}

	private boolean isPaused(StaffNotice notice) {
		Duration pause = settings.get().getNoticePause();
		if (pause == null || !pause.isPositive()) return false;

		Instant now = clock.instant();
		synchronized (told) {
			told.values().removeIf(at -> !at.isAfter(now.minus(pause)));

			return told.putIfAbsent(notice.getPlayer() + " " + notice.getRules(), now) != null;
		}
	}

	/**
	 * Takes notices to other servers.
	 */
	@FunctionalInterface
	public interface Publisher {
		/**
		 * Sends a notice.
		 *
		 * @param notice the notice
		 */
		void publish(@NotNull StaffNotice notice);
	}
}
