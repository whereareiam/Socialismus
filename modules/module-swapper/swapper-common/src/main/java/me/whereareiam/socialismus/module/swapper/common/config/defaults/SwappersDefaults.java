package me.whereareiam.socialismus.module.swapper.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.SwapSound;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.SwappersConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The files Swapper writes when {@code swappers/} is empty, as showcases: {@code emojis}, {@code phrases} and
 * {@code links}. Every symbol is one the game's own font holds since Minecraft 1.16.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SwappersDefaults {
	/**
	 * Returns the default files by name.
	 *
	 * @return the files
	 */
	public static @NotNull Map<String, SwappersConfig> files() {
		Map<String, SwappersConfig> files = new LinkedHashMap<>();
		files.put("emojis", new SwappersConfig(new ArrayList<>(List.of(emojis(), seasonal()))));
		files.put("phrases", new SwappersConfig(new ArrayList<>(List.of(phrases()))));
		files.put("links", new SwappersConfig(new ArrayList<>(List.of(links()))));

		return files;
	}

	private static Swapper emojis() {
		return Swapper.builder()
				.id("emojis")
				.hover("<gray>{matched}")
				.sound(SwapSound.builder().sound("minecraft:entity.experience_orb.pickup").volume(0.5f).build())
				.swaps(List.of(
						written("☺", ":smile:", ":)"),
						written("☹", ":sad:", ":("),
						written("<red>❤</red>", ":heart:", "<3"),
						written("<yellow>★</yellow>", ":star:"),
						written("☠", ":skull:"),
						written("♪", ":music:"),
						written("<green>✔</green>", ":yes:"),
						written("<red>✖</red>", ":no:"),
						// One of them at random, each time.
						Swap.builder().written(List.of(":dice:")).content(List.of("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")).build()
				))
				.build();
	}

	private static Swapper seasonal() {
		return Swapper.builder()
				.id("seasonal")
				.hover("<gray>{matched}")
				.requires(ConditionLists.permission("socialismus.swapper.seasonal"))
				.swaps(List.of(
						written("<aqua>❄</aqua>", ":snow:"),
						written("<yellow>☀</yellow>", ":sun:"),
						written("<blue>☂</blue>", ":rain:"),
						written("<white>☃</white>", ":snowman:")
				))
				.build();
	}

	private static Swapper phrases() {
		return Swapper.builder()
				.id("phrases")
				.hover("<gray>{matched}")
				.suggest(false)
				.swaps(List.of(
						written("on my way", "omw"),
						written("be right back", "brb"),
						written("¯\\_(ツ)_/¯", ":shrug:")
				))
				.build();
	}

	private static Swapper links() {
		return Swapper.builder()
				.id("links")
				.hover("<gray>Open {matched}")
				.swaps(List.of(Swap.builder()
						.pattern("https?://\\S+")
						.example("https://example.com")
						.content(List.of("<aqua><click:open_url:\"{matched}\">{matched}</click></aqua>"))
						.build()))
				.build();
	}

	private static Swap written(String content, String... forms) {
		return Swap.builder()
				.written(List.of(forms))
				.content(List.of(content))
				.build();
	}
}
