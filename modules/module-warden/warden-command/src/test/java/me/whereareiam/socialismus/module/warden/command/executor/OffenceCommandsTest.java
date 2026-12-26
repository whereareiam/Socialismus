package me.whereareiam.socialismus.module.warden.command.executor;

import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.OffenceService;
import me.whereareiam.socialismus.module.warden.api.model.offence.Offences;
import me.whereareiam.socialismus.module.warden.api.text.GeneratedWardenMessages;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What {@code /socialismus offences} and {@code /socialismus forgive} tell the staff.
 */
class OffenceCommandsTest {
	private final OffenceService service = mock(OffenceService.class);
	private final RecordingAudience audience = new RecordingAudience();
	private final SocialismusPlayer staff = TestTexts.of(WardenMessages.class).sending(mock(SocialismusPlayer.class));

	@BeforeEach
	void setUp() {
		when(staff.getUniqueId()).thenReturn(UUID.randomUUID());
		when(staff.getAudience()).thenReturn(audience);
		Offences offences = new Offences("Alice", new TreeMap<>(Map.of(
				"caps", List.of(Instant.parse("2026-12-26T10:00:00Z")),
				"links", List.of(Instant.parse("2026-12-20T10:00:00Z"), Instant.parse("2026-12-24T10:00:00Z"))
		)));
		when(service.find(anyString())).thenReturn(Optional.empty());
		when(service.forgive(anyString())).thenReturn(Optional.empty());
		when(service.find("alice")).thenReturn(Optional.of(offences));
		when(service.forgive("alice")).thenReturn(Optional.of(offences));
	}

	@Test
	void theOffencesAreListedByRule_WithHowOftenAndWhenLast() {
		new OffencesCommand(service, new GeneratedWardenMessages()).command(staff, "alice");

		List<String> shown = audience.shown();
		assertEquals(3, shown.size());
		assertTrue(shown.get(0).endsWith("Offences of Alice:"), shown.get(0));
		assertTrue(shown.get(1).startsWith("- caps: 1, last on Dec 26, 2026"), shown.get(1));
		assertTrue(shown.get(2).startsWith("- links: 2, last on Dec 24, 2026"), shown.get(2));
	}

	@Test
	void forgivingNamesThePlayer_AndSaysWhenThereWasNothing() {
		ForgiveCommand forgive = new ForgiveCommand(service, new GeneratedWardenMessages());
		forgive.command(staff, "alice");
		forgive.command(staff, "Bob");
		new OffencesCommand(service, new GeneratedWardenMessages()).command(staff, "Bob");

		assertTrue(audience.shown().get(0).endsWith("Forgot the offences of Alice."));
		assertTrue(audience.shown().get(1).endsWith("Bob has no offences."));
		assertTrue(audience.shown().get(2).endsWith("Bob has no offences."));
	}
}
