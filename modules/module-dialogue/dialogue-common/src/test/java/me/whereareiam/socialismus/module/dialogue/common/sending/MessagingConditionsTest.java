package me.whereareiam.socialismus.module.dialogue.common.sending;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.player.AbsentPlayer;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogueConditions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessagingConditionsTest {
	private final ConditionTexts conditionTexts = mock(ConditionTexts.class);
	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");
	private final SocialismusPlayer bob = TestDataBuilder.mockPlayer("Bob");
	private final DialogueSettings settings = TestDataBuilder.defaultSettings();

	@BeforeEach
	void setUp() {
		settings.getMessaging().setRequires(ConditionLists.permission("dialogue.send"));
		settings.getMessaging().setReaches(ConditionLists.permission("dialogue.receive"));
		when(alice.hasPermission("dialogue.send")).thenReturn(true);
	}

	@Test
	void allowsWhatBothParticipantsMeet() {
		when(bob.hasPermission("dialogue.receive")).thenReturn(true);

		assertTrue(conditions().judge(alice, new Recipient(Participant.of(bob), bob, false)).allowed());
	}

	@Test
	void wordsARefusedRecipientInDialoguesScope() {
		Display reason = Display.chat(Content.of("Bob may not receive"));
		when(conditionTexts.denied(any(), eq("dialogue"), eq(Map.of("recipientName", "Bob")))).thenReturn(Optional.of(reason));

		MessagingConditions.Judgement verdict = conditions().judge(alice, new Recipient(Participant.of(bob), bob, false));

		assertFalse(verdict.allowed());
		assertSame(reason, verdict.reason());
		assertEquals("messaging.reaches[0].permission", refusal().path());
	}

	@Test
	void judgesTheSenderBeforeTheRecipient() {
		when(alice.hasPermission("dialogue.send")).thenReturn(false);

		assertFalse(conditions().judge(alice, new Recipient(Participant.of(bob), bob, false)).allowed());

		Verdict.Failed failed = refusal();
		assertEquals("messaging.requires[0].permission", failed.path());
		assertTrue(failed.about(ConditionParts.SENDER));
		verify(conditionTexts).denied(eq(failed), eq("dialogue"), eq(Map.of("recipientName", "Bob")));
		verify(bob, never()).hasPermission("dialogue.receive");
	}

	@Test
	void refusesARecipientElsewhereWithoutAReason() {
		MessagingConditions.Judgement verdict = conditions().judge(alice, elsewhere());

		assertFalse(verdict.allowed());
		assertNull(verdict.reason());
	}

	@Test
	void allowsARecipientElsewhereWhenAnyoneMayReceive() {
		settings.getMessaging().setReaches(Requirements.none());

		assertTrue(conditions().judge(alice, elsewhere()).allowed());
	}

	@Test
	void checksOnlyTheSenderForARecipientWhoIsAway() {
		Recipient away = new Recipient(Participant.of(bob), null, false);

		assertTrue(conditions().judge(alice, away).allowed());
		when(alice.hasPermission("dialogue.send")).thenReturn(false);
		assertFalse(conditions().judge(alice, away).allowed());
	}

	private Recipient elsewhere() {
		return new Recipient(Participant.of(bob), new AbsentPlayer(bob.getUniqueId(), "Bob"), false);
	}

	private Verdict.Failed refusal() {
		ArgumentCaptor<Verdict.Failed> failed = ArgumentCaptor.forClass(Verdict.Failed.class);
		verify(conditionTexts).denied(failed.capture(), any(), any());

		return failed.getValue();
	}

	private MessagingConditions conditions() {
		return new MessagingConditions(TestDialogueConditions.bound(settings), conditionTexts);
	}
}
