package me.whereareiam.socialismus.platform.velocity.listener.activity;

import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import me.whereareiam.socialismus.platform.velocity.mapper.CommandSourceMapper;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

class ServerChangeListenerTest {
	@Test
	@SuppressWarnings("UnstableApiUsage")
	void onEvent_RegistersThePlayer_BeforeTheServerSendsTheirCommands() {
		PlayerRegistry registry = mock(PlayerRegistry.class);
		UUID id = UUID.randomUUID();
		Player player = mock(Player.class);
		when(player.getUniqueId()).thenReturn(id);
		when(player.getUsername()).thenReturn("Bob");
		when(player.getCurrentServer()).thenReturn(Optional.empty());

		new ServerChangeListener(registry, mock(), new CommandSourceMapper(registry, mock(TextService.class, RETURNS_DEEP_STUBS)))
				.onEvent(new ServerPostConnectEvent(player, null));

		verify(registry).syncPlayerData(argThat(registered -> registered.getUniqueId().equals(id)));
	}
}
