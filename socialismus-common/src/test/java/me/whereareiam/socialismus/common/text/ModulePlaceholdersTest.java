package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.Recipient;
import me.whereareiam.socialismus.common.provider.IntegrationProvider;
import me.whereareiam.socialismus.integration.placeholder.PlaceholderIntegration;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModulePlaceholdersTest {
	private final UUID writer = UUID.randomUUID();
	private final IntegrationProvider integrations = new IntegrationProvider();
	private final PlaceholderIntegration plugin = new Fixed("%town%", "Riverside", true);
	private final ModulePlaceholders placeholders = new ModulePlaceholders(integrations, () -> Set.of(plugin));

	@Test
	void fillsWhatEveryModuleBrings_AndLeavesTheRest() {
		integrations.register(new Fixed("%rank%", "Admin", true));
		integrations.register(new Fixed("%level%", "12", true));

		assertEquals("Admin 12 %other%", placeholders.fill(about(writer), "%rank% %level% %other%"));
	}

	@Test
	void leavesThePlaceholdersOfPluginsToKeystone() {
		integrations.register(plugin);

		assertEquals("%town%", placeholders.fill(about(writer), "%town%"));
	}

	@Test
	void fillsNothing_WithoutTheModuleOrThePlayer() {
		Fixed rank = new Fixed("%rank%", "Admin", true);
		integrations.register(rank);
		assertEquals("%rank%", placeholders.fill(about(null), "%rank%"));

		integrations.unregister(rank);
		integrations.register(new Fixed("%rank%", "Admin", false));
		assertEquals("%rank%", placeholders.fill(about(writer), "%rank%"));
	}

	private static Recipient about(UUID player) {
		Recipient recipient = mock(Recipient.class);
		when(recipient.uniqueId()).thenReturn(Optional.ofNullable(player));

		return recipient;
	}

	private record Fixed(String placeholder, String value, boolean isAvailable) implements PlaceholderIntegration {
		@Override
		public String getName() {
			return placeholder;
		}

		@Override
		public String resolve(UUID uniqueId, String text) {
			return text.replace(placeholder, value);
		}
	}
}
