package me.whereareiam.socialismus.module.colorizer.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.command.picker.PalettePicker;
import me.whereareiam.socialismus.module.colorizer.command.picker.PaletteTexts;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * {@code /color}: shows the palettes, or with one has the player write in it; {@code /color off} takes it away.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChoiceCommand {
	private final ColorizerService service;
	private final PalettePicker picker;
	private final PaletteTexts texts;
	private final ColorizerMessages messages;

	@Definition("color")
	@Command("color [palette]")
	public void choose(@NotNull SocialismusPlayer player, @Argument(value = "palette", suggestions = "usablePalettes") @Nullable String id) {
		if (id == null) {
			picker.open(player);
			return;
		}

		service.palette(id).ifPresentOrElse(
				palette -> choose(player, palette),
				() -> player.send(messages.command().unknown(id))
		);
	}

	@Definition("color-off")
	@Command("color off")
	public void clear(@NotNull SocialismusPlayer player) {
		service.clear(player.getUniqueId());
		player.send(messages.command().cleared());
	}

	private void choose(SocialismusPlayer player, Palette palette) {
		Verdict verdict = service.choose(player, palette);
		if (verdict.passed()) {
			player.send(messages.command().changed(texts.name(palette)));
			return;
		}

		texts.denied(verdict, player).ifPresent(reason -> player.send(messages.command().refused(reason)));
	}
}
