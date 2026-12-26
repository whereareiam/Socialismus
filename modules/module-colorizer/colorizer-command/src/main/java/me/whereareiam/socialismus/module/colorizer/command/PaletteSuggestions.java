package me.whereareiam.socialismus.module.colorizer.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;

import java.util.Collection;

/**
 * Suggests palettes to those who type a command.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PaletteSuggestions {
	private final ColorizerService service;

	/**
	 * Suggests every palette.
	 */
	@Suggestions("palettes")
	public Collection<String> suggestPalettes() {
		return service.palettes().stream().map(Palette::getId).toList();
	}

	/**
	 * Suggests the palettes the sender may use.
	 */
	@Suggestions("usablePalettes")
	public Collection<String> suggestUsablePalettes(CommandContext<SocialismusSender> context) {
		if (!(context.sender() instanceof SocialismusPlayer player)) return suggestPalettes();

		return service.palettes().stream()
				.filter(palette -> service.uses(palette, player).passed())
				.map(Palette::getId)
				.toList();
	}
}
