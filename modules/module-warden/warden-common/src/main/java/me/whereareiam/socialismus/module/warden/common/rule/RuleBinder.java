package me.whereareiam.socialismus.module.warden.common.rule;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Checks;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.common.dictionary.DefaultDictionaries;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * Binds rules as they are written: their conditions with Conditia, and their checks with the settings and
 * dictionaries they name.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RuleBinder {
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Checks checks;
	private final Configura configura;

	/**
	 * Binds the enabled rules.
	 *
	 * @param rules        the rules of every file, in order
	 * @param dictionaries the dictionaries they may name
	 * @param settings     whom the rules leave alone and who is told of a broken one
	 * @param forgetAfter  how long offences count, which no {@code escalation} may look back beyond
	 * @return the book
	 * @throws InvalidRuleException                                 when a rule cannot work as it is written
	 * @throws me.whereareiam.conditia.exception.ConditionException when a list cannot be bound; nothing stays bound
	 */
	public @NotNull RuleBook bind(
			@NotNull List<WardenRule> rules,
			@NotNull DefaultDictionaries dictionaries,
			@NotNull WardenSettings settings,
			@NotNull Duration forgetAfter
	) {
		List<Place> opened = new ArrayList<>();
		List<BoundRule> bound = new ArrayList<>();
		Map<String, String> missing = new LinkedHashMap<>();
		try {
			for (WardenRule rule : rules) {
				if (!rule.isEnabled()) continue;

				RuleCheck.check(rule, forgetAfter);
				if (missing.containsKey(rule.getId()) || bound.stream().anyMatch(other -> other.getId().equals(rule.getId())))
					throw new InvalidRuleException(rule.getId(), "two rules have this id");

				String name = rule.getCheck().names().getFirst();
				Optional<Check<?>> check = checks.find(name);
				if (check.isEmpty()) missing.put(rule.getId(), missing(rule, name));
				else bound.add(bind(rule, name, check.get(), dictionaries, opened));
			}

			return RuleBook.builder()
					.rules(List.copyOf(bound))
					.missing(missing)
					.bypass(audience("settings.bypass", settings.getBypass(), opened))
					.staff(audience("settings.staff", settings.getStaff(), opened))
					.build();
		} catch (RuntimeException failure) {
			opened.forEach(Place::close);
			throw failure;
		}
	}

	private BoundRule bind(WardenRule rule, String name, Check<?> check, Dictionaries dictionaries, List<Place> opened) {
		RuleCheck.checkCensoring(rule, name, check.isCensoring());
		Requirements requires = rule.getRequires() == null ? Requirements.none() : rule.getRequires();

		return BoundRule.builder()
				.id(rule.getId())
				.check(name)
				.detector(detector(rule, check, name, dictionaries))
				.requires(place("rules." + rule.getId() + ".requires", requires, opened))
				.places(rule.getPlaces() == null ? List.of() : List.copyOf(rule.getPlaces()))
				.reaction(rule.getReaction() == null ? new Reaction() : rule.getReaction())
				.escalation(RuleCheck.strictestFirst(rule))
				.build();
	}

	// An empty list means nobody here, while a list of conditions without any lets everyone pass.
	private Place audience(String path, Requirements list, List<Place> opened) {
		return list == null || Requirements.none().equals(list) ? null : place(path, list, opened);
	}

	private Place place(String path, Requirements requires, List<Place> opened) {
		Place place = conditions.place(path, requires, SENDER);
		opened.add(place);

		return texts.checked(place);
	}

	private <S> Detector detector(WardenRule rule, Check<S> check, String name, Dictionaries dictionaries) {
		try {
			return check.prepare(settings(check.settings(), rule.getCheck().settings(name)), dictionaries);
		} catch (IllegalArgumentException failure) {
			throw new InvalidRuleException(rule.getId(), failure.getMessage());
		}
	}

	// A setting the check does not know is refused, so a typo does not go unnoticed.
	private <S> S settings(Class<S> type, JsonNode written) {
		try {
			return configura.mapper().readerFor(type)
					.with(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
					.readValue(written);
		} catch (JsonMappingException failure) {
			throw new IllegalArgumentException(failure.getOriginalMessage(), failure);
		} catch (IOException failure) {
			throw new IllegalArgumentException(failure.getMessage(), failure);
		}
	}

	private static String missing(WardenRule rule, String name) {
		if (name.contains(":")) return name;

		throw new InvalidRuleException(rule.getId(), "there is no check " + name + "; use words, links, repeated, flood, caps or one of a module");
	}
}
