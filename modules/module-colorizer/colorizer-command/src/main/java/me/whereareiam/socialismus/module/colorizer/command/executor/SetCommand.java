package me.whereareiam.socialismus.module.colorizer.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.command.picker.PaletteTexts;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * {@code /color set}: an admin or the console has a player write in a palette, whatever it requires.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SetCommand {
	private final ColorizerService service;
	private final PlayerRegistry players;
	private final PaletteTexts texts;
	private final ColorizerMessages messages;

	@Definition("color-set")
	@Command("color set <player> <palette>")
	public void set(
			@NotNull SocialismusSender sender,
			@Argument(value = "player", suggestions = "players") @NotNull String name,
			@Argument(value = "palette", suggestions = "palettes") @NotNull String id
	) {
		Optional<SocialismusPlayer> target = players.findPlayer(name);
		if (target.isEmpty()) {
			sender.send(messages.command().playerNotFound(name));
			return;
		}

		service.palette(id).ifPresentOrElse(
				palette -> give(sender, target.get(), palette),
				() -> sender.send(messages.command().unknown(id))
		);
	}

	private void give(SocialismusSender sender, SocialismusPlayer target, Palette palette) {
		service.give(target.getUniqueId(), palette);

		Value name = texts.name(palette);
		sender.send(messages.command().given(target.getUsername(), name));
		if (target.isHostedHere() && !target.getUniqueId().equals(sender.getUniqueId()))
			target.send(messages.command().changed(name));
	}
}
