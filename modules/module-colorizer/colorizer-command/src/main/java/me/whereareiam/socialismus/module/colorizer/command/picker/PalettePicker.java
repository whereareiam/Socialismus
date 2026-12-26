package me.whereareiam.socialismus.module.colorizer.command.picker;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.Pagination;
import me.whereareiam.commandant.builder.PaginationBuilder;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.command.CommandLines;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Shows the palettes in the chat: a tab of colours and one of gradients, their names in a row, and below them how a
 * message looks in the one looked at.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PalettePicker {
	private final ColorizerService service;
	private final PaletteTexts texts;
	private final ColorizerMessages messages;
	private final CommandLines lines;
	private final Provider<ColorizerCommands> commands;
	private final Provider<Commands> coreCommands;

	/**
	 * Shows the palette a player chose, or the first one, among those of its kind.
	 *
	 * @param player the player
	 */
	public void open(@NotNull SocialismusPlayer player) {
		service.chosen(player.getUniqueId())
				.or(() -> service.palettes().stream().findFirst())
				.ifPresentOrElse(palette -> preview(player, palette), () -> player.send(messages.palettes().none()));
	}

	/**
	 * Shows a page of one kind: with the palette the player chose when it is there, else with its first one.
	 *
	 * @param player the player
	 * @param kind   the kind
	 * @param page   the page, from 1; one past the last shows the last
	 */
	public void list(@NotNull SocialismusPlayer player, @NotNull Kind kind, int page) {
		List<Palette> palettes = of(kind);
		if (palettes.isEmpty()) {
			player.send(messages.palettes().none());
			return;
		}

		int pages = (palettes.size() + pageSize() - 1) / pageSize();
		List<Palette> shown = page(palettes, Math.clamp(page, 1, pages));
		Palette previewed = service.chosen(player.getUniqueId()).filter(shown::contains).orElse(shown.getFirst());

		preview(player, previewed);
	}

	/**
	 * Shows a palette among those of its kind.
	 *
	 * @param player    the player
	 * @param previewed the palette
	 */
	public void preview(@NotNull SocialismusPlayer player, @NotNull Palette previewed) {
		Kind kind = Kind.of(previewed);
		List<Palette> palettes = of(kind);
		int page = palettes.indexOf(previewed) / pageSize() + 1;

		player.send(messages.palettes().list(
				tabs(player, kind),
				names(player, page(palettes, page), previewed),
				player.getUsername(),
				texts.sample(previewed, player),
				action(player, previewed)
		));
		pageLine(kind).build(palettes.size(), page, pageSize()).ifPresent(player::send);
	}

	private Value tabs(SocialismusPlayer player, Kind shown) {
		List<Value> tabs = new ArrayList<>();
		for (Kind kind : Arrays.stream(Kind.values()).filter(each -> !of(each).isEmpty()).toList()) {
			if (!tabs.isEmpty()) tabs.add(Value.text(" "));

			Message tab = kind.tab(messages.palettes().tabs(), kind == shown);
			tabs.add(kind == shown
					? texts.shown(player, tab)
					: texts.button(player, tab, messages.palettes().tabHint(), lines.line("color-list", kind.argument())));
		}

		return Value.joined(tabs);
	}

	private Value names(SocialismusPlayer player, List<Palette> palettes, Palette previewed) {
		ColorizerMessages.Palettes words = messages.palettes();
		List<Value> names = new ArrayList<>();
		for (Palette palette : palettes) {
			if (!names.isEmpty()) names.add(Value.nested(words.separator()));

			Value name = texts.name(palette);
			names.add(palette == previewed
					? texts.shown(player, words.previewed(name))
					: texts.button(player, words.palette(name), words.preview(name), lines.line("color-preview", palette.getId())));
		}

		return Value.joined(names);
	}

	private Value action(SocialismusPlayer player, Palette palette) {
		ColorizerMessages.Palettes words = messages.palettes();
		if (service.worn(player).filter(palette::equals).isPresent()) return texts.shown(player, words.equipped());

		Verdict verdict = service.uses(palette, player);
		if (!verdict.passed()) return texts.denied(verdict, player).orElseGet(() -> Value.text(""));

		return texts.button(player, words.equip(), words.equipHint(), lines.line("color", palette.getId()));
	}

	private List<Palette> of(Kind kind) {
		return service.palettes().stream().filter(palette -> Kind.of(palette) == kind).toList();
	}

	private List<Palette> page(List<Palette> palettes, int page) {
		return palettes.stream().skip((long) (page - 1) * pageSize()).limit(pageSize()).toList();
	}

	private int pageSize() {
		return Math.max(1, commands.get().getBehavior().getListPageSize());
	}

	private PaginationBuilder pageLine(Kind kind) {
		Commands.Behavior.Pagination pagination = coreCommands.get().getBehavior().getPagination();
		Pagination.Builder builder = Pagination.builder()
				.showIfOnePage(pagination.isShowIfOnePage())
				.showPreviousOnFirst(pagination.isShowPreviousOnFirst())
				.showNextOnLast(pagination.isShowNextOnLast());

		Optional<String> list = lines.line("color-list", kind.argument());

		return list.map(line -> builder.pageCommand(page -> line + " " + page)).orElse(builder).build();
	}
}
