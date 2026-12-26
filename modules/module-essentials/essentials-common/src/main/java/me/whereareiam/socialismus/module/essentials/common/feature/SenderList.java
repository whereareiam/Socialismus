package me.whereareiam.socialismus.module.essentials.common.feature;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A list of a feature's file, about the player who writes.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class SenderList implements AutoCloseable {
	private final Place place;
	private final boolean empty;

	/**
	 * Binds a list.
	 *
	 * @param conditions binds it
	 * @param texts      checks the texts it carries
	 * @param path       where it stands, such as {@code lock.bypass}
	 * @param requires   the list, {@code null} for an empty one
	 * @return the bound list
	 * @throws me.whereareiam.conditia.exception.ConditionException when it cannot be bound
	 */
	public static @NotNull SenderList bind(
			@NotNull Conditions conditions,
			@NotNull ConditionTexts texts,
			@NotNull String path,
			@Nullable Requirements requires
	) {
		Requirements list = requires == null ? Requirements.none() : requires;
		Place place = conditions.place(path, list, ConditionParts.SENDER);

		return new SenderList(texts.checked(place), list.getConditions().items().isEmpty());
	}

	/**
	 * Checks whether a player meets the list; everyone meets an empty one.
	 *
	 * @param player the player
	 * @return the verdict
	 */
	public @NotNull Verdict check(@NotNull SocialismusPlayer player) {
		return place.check(Situation.of(ConditionParts.SENDER, player));
	}

	/**
	 * Returns whether the list, as a {@code bypass}, spares a player; an empty one spares nobody.
	 *
	 * @param player the player
	 * @return whether they are spared
	 */
	public boolean spares(@NotNull SocialismusPlayer player) {
		return !empty && check(player).passed();
	}

	@Override
	public void close() {
		place.close();
	}
}
