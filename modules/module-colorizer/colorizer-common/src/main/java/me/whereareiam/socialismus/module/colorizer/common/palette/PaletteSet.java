package me.whereareiam.socialismus.module.colorizer.common.palette;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.common.colouring.Gradient;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * One generation of the palettes on offer with their colours read and their lists bound, made when they are loaded
 * and closed when they are reloaded.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class PaletteSet implements AutoCloseable {
	private final Map<String, Offer> offers;

	/**
	 * A set without palettes, used before Colorizer's lists are bound.
	 *
	 * @return the set
	 */
	public static @NotNull PaletteSet empty() {
		return new PaletteSet(Map.of());
	}

	/**
	 * Reads the colours of the enabled palettes and binds their lists. A palette players could not type or whose
	 * colours cannot be read is logged and left out.
	 *
	 * @param conditions binds the lists
	 * @param texts      checks the texts the lists carry
	 * @param loaded     the palettes of every file in {@code palettes/}
	 * @return the set
	 * @throws me.whereareiam.conditia.exception.ConditionException when a list cannot be bound; nothing stays bound
	 */
	public static @NotNull PaletteSet bind(@NotNull Conditions conditions, @NotNull ConditionTexts texts, @NotNull List<Palette> loaded) {
		Map<String, Offer> offers = new LinkedHashMap<>();
		try {
			for (Palette palette : loaded) {
				if (!palette.isEnabled() || !isUsable(palette, offers)) continue;

				Optional<Gradient> gradient = Gradient.read(palette.getColors());
				if (gradient.isEmpty()) {
					Logger.warn("The palette %s is left out, as its colors %s are not all names or codes such as #ff5f6d", palette.getId(), palette.getColors());
					continue;
				}

				Requirements requires = palette.getRequires() == null ? Requirements.none() : palette.getRequires();
				Place place = texts.checked(conditions.place("palettes." + palette.getId() + ".requires", requires, SENDER));
				offers.put(key(palette.getId()), new Offer(palette, gradient.get(), place));
			}
		} catch (RuntimeException failure) {
			offers.values().forEach(offer -> offer.requires().close());
			throw failure;
		}

		return new PaletteSet(offers);
	}

	private static boolean isUsable(Palette palette, Map<String, Offer> offers) {
		String id = palette.getId();
		if (id == null || id.isBlank() || id.chars().anyMatch(Character::isWhitespace)) {
			Logger.warn("The palette %s is left out, as players type its id, which needs to be one word", id);
			return false;
		}
		if (offers.containsKey(key(id))) {
			Logger.warn("Colorizer knows the palette %s already; the second one is left out", id);
			return false;
		}

		return true;
	}

	/**
	 * Returns the palettes.
	 *
	 * @return the palettes, in the order of their files
	 */
	public @NotNull List<Palette> list() {
		return offers.values().stream().map(Offer::palette).toList();
	}

	/**
	 * Finds a palette by its id.
	 *
	 * @param id the id, in any case
	 * @return the palette
	 */
	public @NotNull Optional<Palette> find(@NotNull String id) {
		return Optional.ofNullable(offers.get(key(id))).map(Offer::palette);
	}

	/**
	 * Checks whether a player may use a palette: its {@code requires}.
	 *
	 * @param palette the palette
	 * @param player  the player
	 * @return the verdict; what it records, such as a cooldown, is recorded once a message in it was sent
	 * @throws IllegalArgumentException when the palette is not in this set
	 */
	public @NotNull Verdict uses(@NotNull Palette palette, @NotNull SocialismusPlayer player) {
		return offer(palette).requires().check(Situation.of(SENDER, player));
	}

	/**
	 * Returns the colours of a palette.
	 *
	 * @param palette the palette
	 * @return its colours
	 * @throws IllegalArgumentException when the palette is not in this set
	 */
	public @NotNull Gradient gradient(@NotNull Palette palette) {
		return offer(palette).gradient();
	}

	/**
	 * Returns what a player with a choice writes in.
	 *
	 * @param choice the choice
	 * @param player the player
	 * @return what they write in, empty when it is not in this set or they do not meet what it requires
	 */
	public @NotNull Optional<Worn> worn(@NotNull PaletteChoices.Choice choice, @NotNull SocialismusPlayer player) {
		Offer offer = offers.get(key(choice.palette()));
		if (offer == null) return Optional.empty();
		if (choice.given()) return Optional.of(new Worn(offer.palette(), offer.gradient(), null));

		Verdict verdict = uses(offer.palette(), player);

		return verdict.passed() ? Optional.of(new Worn(offer.palette(), offer.gradient(), verdict)) : Optional.empty();
	}

	@Override
	public void close() {
		offers.values().forEach(offer -> offer.requires().close());
	}

	// By id, so a palette found before a reload still names the one after it.
	private Offer offer(Palette palette) {
		Offer offer = offers.get(key(palette.getId()));
		if (offer == null) throw new IllegalArgumentException("There is no palette " + palette.getId());

		return offer;
	}

	private static String key(String id) {
		return id.toLowerCase(Locale.ROOT);
	}

	/**
	 * What a player writes in now.
	 *
	 * @param palette  the palette
	 * @param gradient its colours
	 * @param verdict  what let them, recorded once a message was sent; {@code null} when it was given to them
	 */
	public record Worn(@NotNull Palette palette, @NotNull Gradient gradient, @Nullable Verdict verdict) {
	}

	private record Offer(Palette palette, Gradient gradient, Place requires) {
	}
}
