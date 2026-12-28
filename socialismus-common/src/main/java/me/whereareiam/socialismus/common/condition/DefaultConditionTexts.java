package me.whereareiam.socialismus.common.condition;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class DefaultConditionTexts implements ConditionTexts {
	/**
	 * The prefix of Socialismus's own texts of the reasons, which every feature falls back to.
	 */
	private static final String CONDITIONS = "socialismus.conditions";

	private final TextService texts;

	@Inject
	public DefaultConditionTexts(@NotNull TextService texts) {
		this.texts = texts;
	}

	@Override
	public @NotNull Optional<Display> denied(
			@NotNull Verdict.Failed failed,
			@NotNull String prefix,
			@NotNull Map<String, String> values
	) {
		Optional<String> denied = failed.wording(Word.DENIED.word()).or(() -> reference(failed, prefix));
		Optional<String> hint = failed.wording(Word.HINT.word());

		String source = Stream.of(denied, hint)
				.flatMap(Optional::stream)
				.filter(text -> !text.isBlank())
				.collect(Collectors.joining("\n"));
		if (source.isEmpty()) return Optional.empty();

		Map<String, Value> filled = new LinkedHashMap<>();
		values.forEach((name, value) -> filled.put(name, Value.text(value)));
		failed.reason().map(Reason::values).orElse(Map.of()).forEach((name, value) -> filled.put(name, Value.text(value)));

		return Optional.of(Display.chat(Content.of(source)).with(filled));
	}

	// The text of the reason: under the feature's prefix before Socialismus's own, and in each for the part the
	// condition was about before anyone.
	private Optional<String> reference(Verdict.Failed failed, String prefix) {
		Optional<String> key = failed.key().map(DefaultConditionTexts::segments);
		if (key.isEmpty()) return Optional.empty();

		List<String> keys = new ArrayList<>();
		for (Part<?> part : failed.parts())
			keys.add(Word.DENIED.word() + "." + part.getName() + "." + key.get());
		keys.add(Word.DENIED.word() + "." + key.get());

		List<String> candidates = new ArrayList<>();
		if (!prefix.isEmpty()) keys.forEach(each -> candidates.add(prefix + "." + each));
		keys.forEach(each -> candidates.add(CONDITIONS + "." + each));

		return candidates.stream()
				.filter(texts::has)
				.findFirst()
				.map(found -> "{@" + found + "}");
	}

	@Override
	public @NotNull Place checked(@NotNull Place place) {
		for (Map.Entry<String, String> text : place.wording().entrySet()) {
			List<String> issues = texts.check(Content.of(text.getValue()));
			if (issues.isEmpty()) continue;

			place.close();
			throw new ConditionException(text.getKey(), issues.getFirst());
		}

		return place;
	}

	/**
	 * Warns about every reason of the condition types that no language words under {@code socialismus.conditions.denied.}, so a
	 * module's missing text is found at start, not when its players are told a generic notice.
	 *
	 * @param conditions the condition types
	 */
	public void checkReasons(@NotNull Conditions conditions) {
		for (Map.Entry<String, ConditionType<?>> type : conditions.types().entrySet()) {
			for (Class<? extends Reason> reason : type.getValue().reasons()) {
				String key = CONDITIONS + "." + Word.DENIED.word() + "." + segments(Reason.key(type.getKey(), reason));
				if (!texts.has(key))
					Logger.warn("No text is named %s, so players denied for it are told the generic notice", key);
			}
		}
	}

	// A module's condition is named <module id>:<name>; a key has no colons, so the module's id is a segment of its
	// own, such as socialismus.conditions.denied.greeter.playtime.short.
	static String segments(String reasonKey) {
		return reasonKey.replace(':', '.');
	}
}
