package me.whereareiam.socialismus.module.warden.common.config.defaults;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.module.warden.api.model.rule.Escalation;
import me.whereareiam.socialismus.module.warden.api.model.rule.Notices;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.api.model.rule.WrittenCheck;
import me.whereareiam.socialismus.module.warden.api.type.Outcome;
import me.whereareiam.socialismus.module.warden.common.config.RulesConfig;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * The files Warden writes when {@code rules/} is empty. All are in force but {@code slurs}, whose dictionary an admin
 * fills first.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RulesDefaults {
	private static final String STAFF = "{@warden.staff-notice}";

	/**
	 * Returns the default files by name.
	 *
	 * @return the files
	 */
	public static @NotNull Map<String, RulesConfig> files() {
		return Map.of(
				"language", new RulesConfig(List.of(insults(), slurs())),
				"links", new RulesConfig(List.of(links())),
				"spam", new RulesConfig(List.of(repeated(), flood(), caps()))
		);
	}

	private static WardenRule insults() {
		ObjectNode words = block();
		words.putArray("in").add("insults");
		words.putArray("except").add("harmless");

		return WardenRule.builder()
				.id("insults")
				.check(check("words", words))
				.reaction(Reaction.builder().outcome(Outcome.CENSOR).build())
				.build();
	}

	private static WardenRule slurs() {
		ObjectNode words = block();
		words.putArray("in").add("slurs");
		Notices notices = notices("{@warden.slurs}");

		return WardenRule.builder()
				.id("slurs")
				.enabled(false)
				.check(check("words", words))
				.reaction(Reaction.builder().notify(notices).build())
				.escalation(List.of(Escalation.builder()
						.offences(3)
						.within(Duration.ofHours(1))
						.reaction(Reaction.builder().notify(notices).commands(List.of("mute {player} 10m")).build())
						.build()))
				.build();
	}

	private static WardenRule links() {
		ObjectNode links = block();
		links.putArray("except").add("websites");

		return refusing("links", links, "{@warden.links}");
	}

	private static WardenRule repeated() {
		return refusing("repeated", block().put("times", 3).put("within", "1m"), "{@warden.repeated}");
	}

	private static WardenRule flood() {
		return refusing("flood", block().put("messages", 5).put("within", "5s"), "{@warden.flood}");
	}

	private static WardenRule caps() {
		return WardenRule.builder()
				.id("caps")
				.check(check("caps", block().put("percent", 70).put("minimumLength", 8)))
				.reaction(Reaction.builder().outcome(Outcome.CENSOR).build())
				.build();
	}

	// A rule named after its check.
	private static WardenRule refusing(String check, ObjectNode settings, String sender) {
		return WardenRule.builder()
				.id(check)
				.check(check(check, settings))
				.reaction(Reaction.builder().notify(notices(sender)).build())
				.build();
	}

	private static WrittenCheck check(String name, ObjectNode settings) {
		return WrittenCheck.read(block().set(name, settings));
	}

	private static ObjectNode block() {
		return JsonNodeFactory.instance.objectNode();
	}

	private static Notices notices(String sender) {
		return Notices.builder()
				.sender(Display.chat(Content.of(sender)))
				.staff(Display.chat(Content.of(STAFF)))
				.build();
	}
}
