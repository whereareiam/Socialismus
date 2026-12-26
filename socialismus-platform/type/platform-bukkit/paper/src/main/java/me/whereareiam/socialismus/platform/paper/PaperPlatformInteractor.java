package me.whereareiam.socialismus.platform.paper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.type.BroadcastTarget;
import me.whereareiam.socialismus.platform.bukkit.common.AbstractBukkitPlatformInteractor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PaperPlatformInteractor extends AbstractBukkitPlatformInteractor {
	private final Plugin plugin;

	@Override
	public void broadcast(Component component, BroadcastTarget target) {
		switch (target) {
			case ALL -> Bukkit.broadcast(component);
			case PLAYERS -> Bukkit.getOnlinePlayers()
					.forEach(player -> player.sendMessage(component));
			case CONSOLE -> Bukkit.getConsoleSender().sendMessage(component);
		}
	}

	// The global region is Folia's place for the console's commands, and the main thread on Paper.
	@Override
	public void runAsConsole(@NotNull String command) {
		Bukkit.getGlobalRegionScheduler().execute(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
	}
}
