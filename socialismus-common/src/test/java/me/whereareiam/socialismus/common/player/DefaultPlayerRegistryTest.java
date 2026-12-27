package me.whereareiam.socialismus.common.player;

import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.player.AbsentPlayer;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerSource;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultPlayerRegistryTest {
	private final DefaultPlayerRegistry players = new DefaultPlayerRegistry(mock(EventManager.class));
	private final PlayerSource source = mock(PlayerSource.class);
	private final SocialismusPlayer bob = new AbsentPlayer(UUID.randomUUID(), "Bob");

	@Test
	void findsAPlayerOfASourceByUniqueId() {
		when(source.findPlayer(bob.getUniqueId())).thenReturn(Optional.of(bob));

		assertEquals(Optional.empty(), players.findPlayer(bob.getUniqueId()));
		players.addSource(source);

		assertEquals(Optional.of(bob), players.findPlayer(bob.getUniqueId()));
	}

	@Test
	void prefersThePlayerThisServerHosts() {
		SocialismusPlayer hosted = new AbsentPlayer(bob.getUniqueId(), "Bob");
		when(source.findPlayer(bob.getUniqueId())).thenReturn(Optional.of(bob));
		players.addSource(source);
		players.syncPlayerData(hosted);

		assertEquals(Optional.of(hosted), players.findPlayer(bob.getUniqueId()));
	}
}
