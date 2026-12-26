package me.whereareiam.socialismus.module.colorizer.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.common.config.dynamic.PalettesConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The files Colorizer writes when {@code palettes/} is empty: {@code colors}, open to everyone, and
 * {@code gradients}, each with its permission.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PalettesDefaults {
	/**
	 * Returns the default files by name.
	 *
	 * @return the files
	 */
	public static @NotNull Map<String, PalettesConfig> files() {
		Map<String, PalettesConfig> files = new LinkedHashMap<>();
		files.put("colors", new PalettesConfig(new ArrayList<>(List.of(
				colour("red", "#ff5f5f"),
				colour("coral", "#ff7f6e"),
				colour("gold", "#ffaa00"),
				colour("lemon", "#fff27a"),
				colour("lime", "#a8ff5a"),
				colour("mint", "#7dffb8"),
				colour("teal", "#2fd6b5"),
				colour("aqua", "#55ffff"),
				colour("sky", "#7fd4ff"),
				colour("blue", "#6f8cff"),
				colour("violet", "#a878ff"),
				colour("pink", "#ff8fd0")
		))));
		files.put("gradients", new PalettesConfig(new ArrayList<>(List.of(
				gradient("sunset", "#ff5f6d", "#ffc371"),
				gradient("ocean", "#2bc0e4", "#6f7bf7"),
				gradient("candy", "#ff6fb5", "#b98cff"),
				gradient("ember", "#ffb347", "#ff4e3a"),
				gradient("forest", "#a8e063", "#2f9e6e"),
				gradient("rainbow", "#ff5f5f", "#ffd75f", "#5fff87", "#5fd7ff", "#af87ff")
		))));

		return files;
	}

	private static Palette colour(String id, String colour) {
		return Palette.builder().id(id).colors(List.of(colour)).build();
	}

	private static Palette gradient(String id, String... colours) {
		return Palette.builder()
				.id(id)
				.colors(List.of(colours))
				.requires(ConditionLists.permission("socialismus.colorizer.palette." + id))
				.build();
	}
}
