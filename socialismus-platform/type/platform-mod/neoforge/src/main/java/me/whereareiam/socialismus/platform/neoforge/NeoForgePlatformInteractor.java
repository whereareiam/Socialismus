package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.platform.neoforge.permission.NeoForgePermissions;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.type.BroadcastTarget;
import me.whereareiam.socialismus.type.Version;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NeoForgePlatformInteractor implements PlatformInteractor {
	private final NeoForgePermissions permissions;

	@Override
	public void broadcast(Component component, BroadcastTarget target) {
		server().map(MinecraftServerAudiences::of).ifPresent(audiences -> audience(audiences, target).sendMessage(component));
	}

	@Override
	public void runAsConsole(@NotNull String command) {
		server().ifPresent(server -> server.execute(() ->
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command)));
	}

	@Override
	public boolean hasPermission(String username, String permission) {
		return server()
				.map(server -> server.getPlayerList().getPlayerByName(username))
				.map(player -> permissions.has(player, permission))
				.orElse(false);
	}

	@Override
	public List<String> getOnlinePlayers() {
		return players().stream().map(ServerPlayer::getScoreboardName).toList();
	}

	@Override
	public int getOnlinePlayersCount() {
		return players().size();
	}

	@Override
	public Version getServerVersion() {
		return Constants.SERVER_VERSION;
	}

	private static Audience audience(MinecraftServerAudiences audiences, BroadcastTarget target) {
		return switch (target) {
			case ALL -> audiences.all();
			case PLAYERS -> audiences.players();
			case CONSOLE -> audiences.console();
		};
	}

	private static List<ServerPlayer> players() {
		return server().map(server -> List.copyOf(server.getPlayerList().getPlayers())).orElse(List.of());
	}

	// None while the server still sets up its mods, when Socialismus already runs.
	private static Optional<MinecraftServer> server() {
		return Optional.ofNullable(ServerLifecycleHooks.getCurrentServer());
	}
}
