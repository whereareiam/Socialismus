package me.whereareiam.socialismus.platform.neoforge.listener.activity;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.platform.neoforge.GameNames;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PlayerWorldChangeListener implements DynamicListener<PlayerEvent.PlayerChangedDimensionEvent> {
	private final PlayerRegistry playerRegistry;

	@Override
	public void onEvent(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			playerRegistry.getPlayerData(player.getUUID()).ifPresent(data -> data.setLocation(GameNames.world(player)));
	}
}
