package me.whereareiam.socialismus.platform.neoforge.listener.connection;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PlayerQuitListener implements DynamicListener<PlayerEvent.PlayerLoggedOutEvent> {
	private final PlayerRegistry playerRegistry;

	@Override
	public void onEvent(PlayerEvent.PlayerLoggedOutEvent event) {
		playerRegistry.removePlayerData(event.getEntity().getUUID());
	}
}
