package me.whereareiam.socialismus.module.chatter.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.Configura;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.keystone.type.part.Chat;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import me.whereareiam.socialismus.module.chatter.common.config.dynamic.AnswersConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The file Chatter writes when {@code answers/} is empty, as a showcase. Only the first answer, which is true on every
 * server, is enabled.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AnswersDefaults {
	/**
	 * Returns the default files by name.
	 *
	 * @param configura reads the lists as it reads them from a file
	 * @return the files
	 */
	public static @NotNull Map<String, AnswersConfig> files(@NotNull Configura configura) {
		AnswerRule commands = AnswerRule.builder()
				.id("commands")
				.requires(requires(configura, words("what|which|list commands"), Map.of("cooldown", "30s")))
				.display(says("commands"))
				.build();

		AnswerRule address = AnswerRule.builder()
				.id("server-address")
				.enabled(false)
				.audience(AnswerAudience.CHAT)
				.requires(requires(
						configura,
						words("what*|which server ip|address", "whats ip"),
						Map.of("cooldown", block("duration", "1m", "shared", "true"))
				))
				.display(says("server-address"))
				.build();

		AnswerRule claim = AnswerRule.builder()
				.id("claim-help")
				.enabled(false)
				.priority(10)
				.question(QuestionVisibility.HIDE)
				.requires(requires(
						configura,
						words("how claim*|protect* land|area|plot|base"),
						Map.of("placeholder", block("text", "%griefprevention_claims%", "is", "0")),
						Map.of("cooldown", "1m")
				))
				.display(says("claim-help"))
				.build();

		AnswerRule kit = AnswerRule.builder()
				.id("starter-kit")
				.enabled(false)
				.requires(requires(configura, words("starter kit"), Map.of("cooldown", "1d")))
				.display(says("starter-kit"))
				.commands(List.of("kit starter {player}"))
				.build();

		return Map.of("default", new AnswersConfig(new ArrayList<>(List.of(commands, address, claim, kit))));
	}

	private static Map<String, Object> words(String... entries) {
		return Map.of("content", Map.of("words", List.of(entries)));
	}

	// Written in this order, which Map.of would shuffle.
	private static Map<String, String> block(String first, String firstValue, String second, String secondValue) {
		Map<String, String> block = new LinkedHashMap<>();
		block.put(first, firstValue);
		block.put(second, secondValue);

		return block;
	}

	@SafeVarargs
	private static Requirements requires(Configura configura, Map<String, Object>... lines) {
		return configura.mapper().convertValue(List.of(lines), Requirements.class);
	}

	private static Display says(String answer) {
		return Display.of(Chat.of(Content.of("{@chatter.name}<dark_gray>:</dark_gray> <white>{@chatter.answers." + answer + "}")));
	}
}
