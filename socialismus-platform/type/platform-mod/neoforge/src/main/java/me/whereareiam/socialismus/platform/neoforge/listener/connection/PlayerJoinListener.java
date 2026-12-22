package me.whereareiam.socialismus.platform.neoforge.listener.connection;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.listener.DynamicListener;
import me.whereareiam.socialismus.platform.neoforge.actor.NeoForgeActors;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PlayerJoinListener implements DynamicListener<PlayerEvent.PlayerLoggedInEvent> {
	private final NeoForgeActors actors;

	@Override
	public void onEvent(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) actors.player(player, player.createCommandSourceStack());
	}
}
