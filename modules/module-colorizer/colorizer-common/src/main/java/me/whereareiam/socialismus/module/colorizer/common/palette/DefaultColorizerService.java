package me.whereareiam.socialismus.module.colorizer.common.palette;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.common.colouring.Colouring;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The palettes with their lists bound, when Colorizer is enabled and again after every reload, and what players chose
 * of them. Before they are bound, there is none.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultColorizerService implements ColorizerService, EventListener {
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Provider<List<Palette>> loaded;
	private final PaletteChoices choices;
	private volatile PaletteSet current = PaletteSet.empty();

	@Override
	public @NotNull List<Palette> palettes() {
		return current.list();
	}

	@Override
	public @NotNull Optional<Palette> palette(@NotNull String id) {
		return current.find(id);
	}

	@Override
	public @NotNull Verdict uses(@NotNull Palette palette, @NotNull SocialismusPlayer player) {
		return current.uses(palette, player);
	}

	@Override
	public @NotNull Optional<Palette> chosen(@NotNull UUID player) {
		return choices.of(player).map(PaletteChoices.Choice::palette).flatMap(this::palette);
	}

	@Override
	public @NotNull Optional<Palette> worn(@NotNull SocialismusPlayer player) {
		return wornBy(player).map(PaletteSet.Worn::palette);
	}

	/**
	 * Returns what a player's messages are coloured in now, with its colours and the verdict that let them.
	 *
	 * @param player the player
	 * @return what they write in, empty when they chose none or do not meet what it requires
	 */
	public @NotNull Optional<PaletteSet.Worn> wornBy(@NotNull SocialismusPlayer player) {
		PaletteSet palettes = current;

		return choices.of(player.getUniqueId()).flatMap(choice -> palettes.worn(choice, player));
	}

	@Override
	public @NotNull Verdict choose(@NotNull SocialismusPlayer player, @NotNull Palette palette) {
		Verdict verdict = uses(palette, player);
		if (verdict.passed()) choices.put(player.getUniqueId(), new PaletteChoices.Choice(palette.getId(), false));

		return verdict;
	}

	@Override
	public void give(@NotNull UUID player, @NotNull Palette palette) {
		choices.put(player, new PaletteChoices.Choice(palette.getId(), true));
	}

	@Override
	public void clear(@NotNull UUID player) {
		choices.remove(player);
	}

	@Override
	public @NotNull Component colour(@NotNull Palette palette, @NotNull Component content) {
		return Colouring.colour(content, current.gradient(palette), List.of());
	}

	/**
	 * Binds the lists of the palettes, replacing those bound before.
	 *
	 * @throws ConditionException when a list cannot be bound; it names the path, and the previous lists stay
	 */
	public synchronized void bind() {
		PaletteSet previous = current;
		current = PaletteSet.bind(conditions, texts, loaded.get());
		previous.close();
	}

	/**
	 * Closes every list, so nothing is coloured until they are bound again.
	 */
	public synchronized void close() {
		current.close();
		current = PaletteSet.empty();
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		try {
			bind();
		} catch (ConditionException exception) {
			Logger.severe("Keeping the palettes as they were: %s", exception.getMessage());
		}
	}
}
