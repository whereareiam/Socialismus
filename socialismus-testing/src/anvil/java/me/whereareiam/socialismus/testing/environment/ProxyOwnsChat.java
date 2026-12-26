package me.whereareiam.socialismus.testing.environment;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Makes the servers' SocialismusNetwork leave their players' chat to the proxy.
 */
public final class ProxyOwnsChat implements Consumer<ServerFiles> {
	@Override
	public void accept(ServerFiles files) {
		files.put("modules/socialismus-network/settings.yml", Map.of("chat", Map.of(
				"enabled", true,
				"owner", "PROXY",
				"preserveFormat", true,
				"clearHistory", true
		)));
	}
}
