package me.whereareiam.socialismus.module.essentials.feature.restrictions;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.common.feature.TestWriting;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettings;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettings.Rule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestrictionsFeatureTest {
	private final TestWriting writing = new TestWriting();
	private final RestrictionsSettings settings = new RestrictionsSettings();
	private final RestrictionsFeature restrictions = new RestrictionsFeature(
			() -> settings,
			writing.getConditions(),
			writing.getConditionTexts(),
			writing.getWritings()
	);
	private final SocialismusPlayer alice = writing.player();
	private final SocialismusPlayer trusted = writing.player("trusted");

	@Test
	void aRuleForEveryChatAndPrivateMessagesHoldsEverywhere() {
		start(new Rule("trusted", List.of("*"), true, ConditionLists.permission("trusted")));

		assertFalse(writing.chats(alice, "global"));
		assertFalse(writing.chats(alice, "local"));
		assertFalse(writing.whispers(alice));
		assertTrue(writing.told(alice).size() == 3, writing.told(alice)::toString);
		assertTrue(writing.chats(trusted, "global"));
		assertTrue(writing.whispers(trusted));
	}

	@Test
	void aRuleHoldsOnlyWhereItSays() {
		start(new Rule("global", List.of("global"), false, ConditionLists.permission("trusted")));

		assertFalse(writing.chats(alice, "global"));
		assertTrue(writing.chats(alice, "local"));
		assertTrue(writing.whispers(alice));
	}

	@Test
	void whatARuleRecordsCountsOnlyWhenEveryRuleLetsTheMessageThrough() {
		start(
				new Rule("calm", List.of("*"), false, ConditionLists.of("cooldown", "1m")),
				new Rule("trusted", List.of("global"), false, ConditionLists.permission("trusted"))
		);

		assertFalse(writing.chats(alice, "global"));
		assertTrue(writing.chats(alice, "local"));
		assertFalse(writing.chats(alice, "local"));
	}

	@Test
	void anEmptyListRefusesNobody_AndNeitherDoesAFeatureThatStopped() {
		start(new Rule("open", List.of("*"), true, Requirements.none()));
		assertTrue(writing.chats(alice, "global"));

		settings.setRules(List.of(new Rule("trusted", List.of("*"), true, ConditionLists.permission("trusted"))));
		restrictions.reload();
		assertFalse(writing.chats(alice, "global"));

		restrictions.stop();
		assertTrue(writing.chats(alice, "global"));
	}

	private void start(Rule... rules) {
		settings.setRules(List.of(rules));
		restrictions.start();
	}
}
