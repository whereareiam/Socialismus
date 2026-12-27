package me.whereareiam.socialismus.module.dialogue.common.unread;

import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.api.text.GeneratedDialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class AgesTest {
	private final Ages ages = new Ages(new GeneratedDialogueMessages());

	@Test
	void saysTheLargestUnitAlone() {
		assertEquals("just now", worded(Duration.ofSeconds(59)));
		assertEquals("59 min ago", worded(Duration.ofMinutes(59)));
		assertEquals("19 h ago", worded(Duration.ofHours(19).plusMinutes(30)));
		assertEquals("3 d ago", worded(Duration.ofDays(3).plusHours(5)));
	}

	private String worded(Duration age) {
		RecordingAudience audience = new RecordingAudience();
		SocialismusPlayer player = TestTexts.of(DialogueMessages.class).sending(TestDataBuilder.mockPlayer("Alice"));
		when(player.getAudience()).thenReturn(audience);
		player.send(ages.of(age));

		return audience.shown().getFirst();
	}
}
