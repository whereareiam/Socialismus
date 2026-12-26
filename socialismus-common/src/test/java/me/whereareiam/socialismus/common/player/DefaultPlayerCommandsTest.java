package me.whereareiam.socialismus.common.player;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.service.PlatformInteractor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DefaultPlayerCommandsTest {
	private final PlatformInteractor platform = mock(PlatformInteractor.class);
	private final DefaultPlayerCommands commands = new DefaultPlayerCommands(platform);

	@BeforeAll
	static void initLogger() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void theCommandsRunInOrderWithTheirValues() {
		commands.run("rules.links", List.of("mute {player} 10m {rule}", "say hi"), "Alice", Map.of("rule", "links"));

		var order = inOrder(platform);
		order.verify(platform).runAsConsole("mute Alice 10m links");
		order.verify(platform).runAsConsole("say hi");
	}

	@Test
	void noneRunForANameThatCouldChangeThem() {
		commands.run("rules.links", List.of("ban {player}"), "@a", Map.of());

		verify(platform, never()).runAsConsole(any());
	}
}
