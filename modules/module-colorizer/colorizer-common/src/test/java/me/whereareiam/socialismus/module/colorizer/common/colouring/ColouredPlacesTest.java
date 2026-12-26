package me.whereareiam.socialismus.module.colorizer.common.colouring;

import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;

class ColouredPlacesTest {
	@Test
	void aPlaceNobodyCanWriteInIsReported() {
		LoggingHelper log = mock(LoggingHelper.class);
		Logger.init(log);
		DefaultWritings writings = new DefaultWritings(new GeneratedChatMessages());
		writings.addPlace(WritingPlace.of("chat", Written.class));
		ColorizerSettings settings = new ColorizerSettings();
		settings.setPlaces(List.of("*", "chat", "dialog:private"));
		settings.setExcluded(List.of("chat/staff"));

		new ColouredPlaces(() -> settings, writings).check();

		List<String> reported = mockingDetails(log).getInvocations().stream()
				.map(Object::toString)
				.filter(line -> line.contains("Colorizer's settings name the place"))
				.toList();
		assertEquals(1, reported.size(), reported.toString());
		assertTrue(reported.getFirst().contains("dialog:private"), reported.toString());
	}
}
