package me.whereareiam.socialismus.module.colorizer.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.command.picker.Kind;
import me.whereareiam.socialismus.module.colorizer.command.picker.PalettePicker;
import org.incendo.cloud.annotation.specifier.Range;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Default;
import org.jetbrains.annotations.NotNull;

/**
 * Looks through the palettes: {@code /color list} and {@code /color preview}, which the clicks in {@code /color} run.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PickerCommand {
	private final ColorizerService service;
	private final PalettePicker picker;
	private final ColorizerMessages messages;

	@Definition("color-list")
	@Command("color list <kind> [page]")
	public void list(
			@NotNull SocialismusPlayer player,
			@Argument("kind") @NotNull Kind kind,
			@Argument("page") @Default("1") @Range(min = "1") int page
	) {
		picker.list(player, kind, page);
	}

	@Definition("color-preview")
	@Command("color preview <palette>")
	public void preview(@NotNull SocialismusPlayer player, @Argument(value = "palette", suggestions = "palettes") @NotNull String id) {
		service.palette(id).ifPresentOrElse(
				palette -> picker.preview(player, palette),
				() -> player.send(messages.command().unknown(id))
		);
	}
}
