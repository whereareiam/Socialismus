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
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static me.whereareiam.socialismus.model.condition.ConditionParts.RECIPIENT;

/**
 * The conditions of the announcements, about the player who would receive them: bound when Chirper is enabled and
 * again after every reload, and handed out per announcement as its {@link Reach}. The parts of an announcement's
 * display carry conditions of their own, which Keystone checks; they are closed here once the announcements that
 * hold them are replaced.
 */
@Singleton
public class AnnouncementConditions implements EventListener {
	private final Conditions conditions;
	private final Provider<List<Announcement>> announcements;

	private volatile Map<String, Reach> reaches = Map.of();
	private volatile List<Announcement> bound = List.of();

	@Inject
	public AnnouncementConditions(@NotNull Conditions conditions, @NotNull Provider<List<Announcement>> announcements) {
		this.conditions = conditions;
		this.announcements = announcements;
	}

	/**
	 * Binds the conditions of every announcement, replacing those bound before.
	 *
	 * @throws ConditionException when a list cannot be bound; it names the list's path, and the previous conditions
	 *                            stay
	 */
	public synchronized void bind() {
		List<Announcement> current = List.copyOf(announcements.get());
		Map<String, Reach> next = new HashMap<>();
		try {
			for (Announcement announcement : current) next.put(announcement.getId(), Reach.bind(conditions, announcement));
		} catch (ConditionException exception) {
			next.values().forEach(Reach::close);
			throw exception;
		}

		Map<String, Reach> previous = reaches;
		List<Announcement> before = bound;
		reaches = Map.copyOf(next);
		bound = current;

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
	 * Closes the conditions of every announcement and of their displays.
	 */
	public synchronized void close() {
		reaches.values().forEach(Reach::close);
		reaches = Map.of();
		bound.stream().map(Announcement::getDisplay).filter(display -> display != null).forEach(Display::close);
		bound = List.of();
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		try {
			bind();
		} catch (ConditionException exception) {
			Logger.severe("Keeping the conditions of the announcements as they were: %s", exception.getMessage());
		}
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
	 * Who one announcement reaches: the players who meet its {@code requires}.
	 */
	public static final class Reach {
		private final Place place;

		private Reach(Place place) {
			this.place = place;
		}

		private static Reach bind(Conditions conditions, Announcement announcement) {
			Requirements requires = announcement.getRequires() == null ? Requirements.none() : announcement.getRequires();

			return new Reach(conditions.place("announcements." + announcement.getId() + ".requires", requires, RECIPIENT));
		}

		/**
		 * Checks whether the announcement reaches a player.
		 *
		 * @param recipient the player
		 * @return whether the player receives it
		 */
		public boolean reaches(@NotNull SocialismusPlayer recipient) {
			return place.check(Situation.of(RECIPIENT, recipient)).passed();
		}

		private void close() {
			place.close();
		}
	}
}
