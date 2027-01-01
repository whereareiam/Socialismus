package me.whereareiam.socialismus.module.chirper.common.condition;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.model.announcer.Announcer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static me.whereareiam.socialismus.model.condition.ConditionParts.RECIPIENT;

/**
 * The conditions of the announcers and their announcements, about the player who would receive them: bound when Chirper
 * is enabled and again after every reload, and handed out per announcer and announcement as its {@link Reach}. The parts of an announcement's
 * display carry conditions of their own, which Keystone checks; they are closed here once the announcements that
 * hold them are replaced.
 */
@Singleton
public class AnnouncementConditions {
	private final Conditions conditions;
	private final Provider<List<Announcer>> announcers;
	private final Provider<List<Announcement>> announcements;

	private volatile Map<Announcer, Reach> announcerReaches = Map.of();
	private volatile Map<String, Reach> reaches = Map.of();
	private volatile List<Announcement> bound = List.of();

	@Inject
	public AnnouncementConditions(
			@NotNull Conditions conditions,
			@NotNull Provider<List<Announcer>> announcers,
			@NotNull Provider<List<Announcement>> announcements
	) {
		this.conditions = conditions;
		this.announcers = announcers;
		this.announcements = announcements;
	}

	/**
	 * Binds the conditions of every announcer and announcement, replacing those bound before.
	 *
	 * @throws ConditionException when a list cannot be bound; it names the list's path, and the previous conditions
	 *                            stay
	 */
	public synchronized void bind() {
		List<Announcement> current = List.copyOf(announcements.get());
		Map<Announcer, Reach> nextAnnouncers = new LinkedHashMap<>();
		Map<String, Reach> next = new HashMap<>();
		try {
			for (Announcer announcer : announcers.get())
				nextAnnouncers.put(announcer, bind("announcers[" + nextAnnouncers.size() + "]", announcer.getRequires()));
			for (Announcement announcement : current)
				next.put(announcement.getId(), bind("announcements." + announcement.getId(), announcement.getRequires()));
		} catch (ConditionException exception) {
			nextAnnouncers.values().forEach(Reach::close);
			next.values().forEach(Reach::close);
			throw exception;
		}

		Map<Announcer, Reach> previousAnnouncers = announcerReaches;
		Map<String, Reach> previous = reaches;
		List<Announcement> before = bound;
		announcerReaches = Collections.unmodifiableMap(nextAnnouncers);
		reaches = Map.copyOf(next);
		bound = current;

		previousAnnouncers.values().forEach(Reach::close);
		previous.values().forEach(Reach::close);
		// A display that was read again is a new one, with conditions of its own; one that was not is still in use.
		Set<Display> kept = Collections.newSetFromMap(new IdentityHashMap<>());
		current.forEach(announcement -> kept.add(announcement.getDisplay()));
		before.stream()
				.map(Announcement::getDisplay)
				.filter(display -> display != null && !kept.contains(display))
				.forEach(Display::close);
	}

	/**
	 * Closes the conditions of every announcer, of every announcement and of their displays.
	 */
	public synchronized void close() {
		announcerReaches.values().forEach(Reach::close);
		announcerReaches = Map.of();
		reaches.values().forEach(Reach::close);
		reaches = Map.of();
		bound.stream().map(Announcement::getDisplay).filter(display -> display != null).forEach(Display::close);
		bound = List.of();
	}

	private Reach bind(String path, @Nullable Requirements requires) {
		return new Reach(conditions.place(path + ".requires", requires == null ? Requirements.none() : requires, RECIPIENT));
	}

	/**
	 * Returns the announcers whose conditions are bound, each with who it reaches.
	 */
	public @NotNull Map<Announcer, Reach> announcers() {
		return announcerReaches;
	}

	/**
	 * Finds who an announcement reaches.
	 *
	 * @param announcement the announcement
	 * @return who it reaches; empty before Chirper is enabled or for an announcement Chirper does not hold
	 */
	public @NotNull Optional<Reach> of(@NotNull Announcement announcement) {
		return Optional.ofNullable(reaches.get(announcement.getId()));
	}

	/**
	 * Who an announcer or one announcement reaches: the players who meet its {@code requires}.
	 */
	public static final class Reach {
		private final Place place;

		private Reach(Place place) {
			this.place = place;
		}

		/**
		 * Checks whether a player meets the conditions.
		 *
		 * @param recipient the player
		 * @return whether the player is reached
		 */
		public boolean reaches(@NotNull SocialismusPlayer recipient) {
			return place.check(Situation.of(RECIPIENT, recipient)).passed();
		}

		private void close() {
			place.close();
		}
	}
}
