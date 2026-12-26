package me.whereareiam.socialismus.module.roomster.common.condition;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static me.whereareiam.socialismus.model.condition.ConditionParts.RECIPIENT;
import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * The lists of Roomster's settings, bound when Roomster is enabled and again after every reload. Before they are bound,
 * nobody meets one.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomsterConditions implements EventListener {
	private static final RoomsterSettings.Limit NOTHING = new RoomsterSettings.Limit(0, 0, 0, Requirements.none());

	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Provider<RoomsterSettings> settings;

	private volatile @Nullable RoomsterPlaces places;

	/**
	 * Binds the lists, replacing those bound before.
	 *
	 * @throws ConditionException when a list cannot be bound; it names the path, and the previous lists stay
	 */
	public synchronized void bind() {
		RoomsterPlaces previous = places;
		places = RoomsterPlaces.bind(conditions, texts, settings.get());
		if (previous != null) previous.close();
	}

	/**
	 * Closes every list.
	 */
	public synchronized void close() {
		if (places != null) places.close();
		places = null;
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		try {
			bind();
		} catch (ConditionException exception) {
			Logger.severe("Keeping Roomster's conditions as they were: %s", exception.getMessage());
		}
	}

	/**
	 * Checks whether a player may make rooms: {@code creation}.
	 *
	 * @param player     the player
	 * @param visibility the kind of room
	 * @return the verdict; what it records, such as a cooldown, is recorded once the room was made
	 */
	public @NotNull Verdict creates(@NotNull SocialismusPlayer player, @NotNull RoomVisibility visibility) {
		RoomsterPlaces current = places;
		if (current == null) return unbound("creation");

		Place place = visibility == RoomVisibility.PRIVATE ? current.getPrivateRooms() : current.getPublicRooms();

		return place.check(Situation.of(SENDER, player));
	}

	/**
	 * Returns the limits of a player: the last entry of {@code limits} they meet.
	 *
	 * @param player the player, on this server
	 * @return the limits, none of anything when they meet no entry
	 */
	public @NotNull RoomsterSettings.Limit limit(@NotNull SocialismusPlayer player) {
		RoomsterPlaces current = places;
		if (current == null) return NOTHING;

		return current.getLimits().reversed().stream()
				.filter(limit -> limit.place().check(Situation.of(SENDER, player)).passed())
				.map(RoomsterPlaces.BoundLimit::limit)
				.findFirst()
				.orElse(NOTHING);
	}

	/**
	 * Checks whether a player may be invited by another: {@code invites.reaches}.
	 *
	 * @param recipient the invited player
	 * @param sender    who invites them
	 * @return whether they may
	 */
	public boolean invites(@NotNull SocialismusPlayer recipient, @NotNull SocialismusPlayer sender) {
		RoomsterPlaces current = places;

		return current != null && current.getInvites().check(Situation.of(RECIPIENT, recipient).and(SENDER, sender)).passed();
	}

	/**
	 * Checks whether a player manages every room: {@code manage}.
	 *
	 * @param player the player
	 * @return whether they do
	 */
	public boolean manages(@NotNull SocialismusPlayer player) {
		RoomsterPlaces current = places;

		return current != null && current.getManage().check(Situation.of(SENDER, player)).passed();
	}

	private static Verdict unbound(String path) {
		return new Verdict.Broken(path, path, new IllegalStateException(path + " cannot be checked here"));
	}
}
