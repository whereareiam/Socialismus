package me.whereareiam.socialismus.util;

import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.integration.placeholder.PlaceholderIntegration;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class PlaceholderUtil {
	/**
	 * Resolves a text's placeholders for a player through every available placeholder integration, one after the
	 * other, so each fills those it knows.
	 *
	 * @param integrations the integrations, of any kind
	 * @param uniqueId     the player's unique id
	 * @param text         the text
	 * @return the text with its placeholders resolved, empty when no placeholder integration is available
	 */
	public static @NotNull Optional<String> resolve(
			@NotNull Collection<? extends Integration> integrations,
			@NotNull UUID uniqueId,
			@NotNull String text
	) {
		List<PlaceholderIntegration> available = integrations.stream()
				.filter(PlaceholderIntegration.class::isInstance)
				.filter(Integration::isAvailable)
				.map(PlaceholderIntegration.class::cast)
				.toList();
		if (available.isEmpty()) return Optional.empty();

		String resolved = text;
		for (PlaceholderIntegration integration : available) resolved = resolve(integration, uniqueId, resolved);

		return Optional.of(resolved);
	}

	public static String resolve(
			@NotNull PlaceholderIntegration integration,
			@NotNull UUID uniqueId,
			@NotNull String text
	) {
		return switch (integration.resolutionMode()) {
			case CHAINED -> resolveChained(integration, uniqueId, text);
			case SINGLE_PASS -> integration.resolve(uniqueId, text);
		};
	}

	public static String resolveChained(
			@NotNull PlaceholderIntegration integration,
			@NotNull UUID uniqueId,
			@NotNull String text
	) {
		String resolved = text;
		Set<String> seenValues = new HashSet<>();

		while (seenValues.add(resolved) && containsPlaceholderSyntax(resolved)) {
			String previous = resolved;
			resolved = integration.resolve(uniqueId, previous);

			if (resolved.equals(previous))
				break;
		}

		return resolved;
	}

	private static boolean containsPlaceholderSyntax(String text) {
		return text.indexOf('%') >= 0;
	}
}
