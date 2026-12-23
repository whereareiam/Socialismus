package me.whereareiam.socialismus.platform.bukkit.common;

import me.whereareiam.keystone.Messenger;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AbstractBukkitPlayerBaseTest {
	private final Player player = mock(Player.class);

	@ParameterizedTest
	@CsvSource({"de_de, de-DE", "be_latn, be-Latn", "cbk_zam, cbk", "sah_sah, sah"})
	void getLanguage_ReadsTheCodeOfTheClient(String code, String tag) {
		when(player.getLocale()).thenReturn(code);

		assertEquals(Optional.of(Locale.forLanguageTag(tag)), socialismusPlayer().getLanguage());
	}

	@Test
	void getLanguage_IsEmptyWhileTheClientHasSentNone() {
		when(player.getLocale()).thenReturn(null, "");

		assertEquals(Optional.empty(), socialismusPlayer().getLanguage());
		assertEquals(Optional.empty(), socialismusPlayer().getLanguage());
	}

	private TestPlayer socialismusPlayer() {
		World world = mock(World.class);
		when(world.getName()).thenReturn("world");
		when(player.getWorld()).thenReturn(world);

		return new TestPlayer(player);
	}

	private static final class TestPlayer extends AbstractBukkitPlayerBase {
		@SuppressWarnings("unchecked")
		private TestPlayer(Player player) {
			super(player, mock(Messenger.class));
		}

		@Override
		public void sendMessage(@NotNull Component message) {
		}

		@Override
		public boolean hasPermission(@NotNull String permission) {
			return false;
		}

		@Override
		public @NotNull Audience getAudience() {
			return Audience.empty();
		}
	}
}
