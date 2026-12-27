package me.whereareiam.socialismus.testing.fixture.titler;

import com.google.inject.Inject;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.integration.placeholder.PlaceholderIntegration;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * The module that brings {@code %journey_title%}: {@code Captain} for Alice and {@code Sailor} for everyone else.
 */
public final class JourneyTitler implements SocialisticModule, PlaceholderIntegration {
	private final Registry<Integration> integrations;
	private final PlayerRegistry players;

	@Inject
	public JourneyTitler(Registry<Integration> integrations, PlayerRegistry players) {
		this.integrations = integrations;
		this.players = players;
	}

	@Override
	public void enable(@NotNull ModuleContext context) {
		integrations.register(this);
	}

	@Override
	public void disable() {
		integrations.unregister(this);
	}

	@Override
	public String getName() {
		return "JourneyTitler";
	}

	@Override
	public boolean isAvailable() {
		return true;
	}

	@Override
	public String resolve(UUID uniqueId, String text) {
		boolean captain = players.getPlayerData(uniqueId).map(SocialismusPlayer::getUsername).filter("Alice"::equals).isPresent();

		return text.replace("%journey_title%", captain ? "Captain" : "Sailor");
	}
}
