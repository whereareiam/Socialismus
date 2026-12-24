package me.whereareiam.socialismus.platform.bukkit.listener.connection;

import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.platform.bukkit.mapper.CommandSenderMapper;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.*;

class PlayerJoinListenerTest {
	@Test
	void onEvent_RegistersThePlayer_BeforeTheServerAsksForTheirCommands() {
		PlayerRegistry registry = mock(PlayerRegistry.class);
		Settings settings = mock(Settings.class, RETURNS_DEEP_STUBS);
		Player player = player();

		new PlayerJoinListener(() -> settings, registry, new CommandSenderMapper(mock(BukkitAudiences.class), registry, mock(TextService.class, RETURNS_DEEP_STUBS)))
				.onEvent(new PlayerJoinEvent(player, "Bob joined"));

		verify(registry).syncPlayerData(argThat(registered -> registered.getUniqueId().equals(player.getUniqueId())));
	}

	private static Player player() {
		World world = mock(World.class);
		when(world.getName()).thenReturn("world");
		Player player = mock(Player.class);
		when(player.getUniqueId()).thenReturn(UUID.randomUUID());
		when(player.getName()).thenReturn("Bob");
		when(player.getWorld()).thenReturn(world);

		return player;
	}
}
