package me.whereareiam.socialismus.module.colorizer.command.picker;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * Words what the commands say about a palette, in its own colours.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PaletteTexts {
	private static final String TEXTS = "colorizer";

	private final ColorizerService service;
	private final ColorizerMessages messages;
	private final TextService texts;
	private final ConditionTexts conditionTexts;

	/**
	 * Returns the name of a palette in its colours.
	 *
	 * @param palette the palette
	 * @return the value
	 */
	public @NotNull Value name(@NotNull Palette palette) {
		return texts.value(service.colour(palette, Component.text(palette.getId())));
	}

	/**
	 * Returns what a message in a palette looks like.
	 *
	 * @param palette the palette
	 * @param viewer  who reads it
	 * @return the value
	 */
	public @NotNull Value sample(@NotNull Palette palette, @NotNull SocialismusPlayer viewer) {
		return texts.value(service.colour(palette, word(viewer, messages.palettes().sample())));
	}

	/**
	 * Returns why a player may not use a palette.
	 *
	 * @param verdict the verdict of its {@code requires}
	 * @param viewer  the player
	 * @return the value, empty when nothing words it or the verdict passed
	 */
	public @NotNull Optional<Value> denied(@NotNull Verdict verdict, @NotNull SocialismusPlayer viewer) {
		if (!(verdict instanceof Verdict.Failed failed)) return Optional.empty();

		return conditionTexts.denied(failed, TEXTS, Map.of()).map(reason -> texts.value(texts.word(viewer, reason)));
	}

	/**
	 * Returns a text as a part of a longer one.
	 *
	 * @param viewer who reads it
	 * @param shown  the text
	 * @return the value
	 */
	public @NotNull Value shown(@NotNull SocialismusPlayer viewer, @NotNull Message shown) {
		return texts.value(word(viewer, shown));
	}

	/**
	 * Returns a text that runs a command when it is clicked.
	 *
	 * @param viewer  who reads it
	 * @param shown   the text
	 * @param hint    what it shows when it is pointed at
	 * @param command the command, empty for a text that cannot be clicked
	 * @return the value
	 */
	public @NotNull Value button(
			@NotNull SocialismusPlayer viewer,
			@NotNull Message shown,
			@NotNull Message hint,
			@NotNull Optional<String> command
	) {
		if (command.isEmpty()) return shown(viewer, shown);

		return texts.value(Component.text()
				.clickEvent(ClickEvent.runCommand(command.get()))
				.hoverEvent(word(viewer, hint))
				.append(word(viewer, shown))
				.build());
	}

	private Component word(SocialismusPlayer viewer, Message message) {
		return texts.messenger().word(texts.recipient(viewer), message);
	}
}
