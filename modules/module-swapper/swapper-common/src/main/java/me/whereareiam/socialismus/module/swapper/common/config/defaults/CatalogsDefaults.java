package me.whereareiam.socialismus.module.swapper.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogCommand;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogMessage;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.CatalogsConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The file Swapper writes when {@code catalogs/} is empty: {@code emojis}, opened with {@code /emojis}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatalogsDefaults {
	/**
	 * Returns the default files by name.
	 *
	 * @return the files
	 */
	public static @NotNull Map<String, CatalogsConfig> files() {
		Catalog emojis = Catalog.builder()
				.id("emojis")
				.command(CatalogCommand.builder()
						.aliases(List.of("emojis", "emoji"))
						.description("See the emojis you can write.")
						.build())
				.shows(List.of("emojis", "seasonal"))
				.message(CatalogMessage.builder()
						.format(List.of(
								" ",
								" <gold><bold>Emojis</bold>",
								" ",
								"  <white>Click an emoji to put it in your chat.</white>",
								" ",
								"  {entries}",
								" {pages}",
								" "
						))
						.entry("{content} <gray>{written}")
						.separator("")
						.perRow(4)
						.columns(true)
						.perPage(48)
						.build())
				.build();

		return Map.of("emojis", new CatalogsConfig(new ArrayList<>(List.of(emojis))));
	}
}
