package me.whereareiam.socialismus.platform.bukkit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.type.BroadcastTarget;
import me.whereareiam.socialismus.platform.bukkit.common.AbstractBukkitPlatformInteractor;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class BukkitPlatformInteractor extends AbstractBukkitPlatformInteractor {
	private final BukkitAudiences audiences;
	private final Plugin plugin;

	@Override
	public void broadcast(Component component, BroadcastTarget target) {
		switch (target) {
			case ALL -> audiences.all().sendMessage(component);
			case PLAYERS -> audiences.players().sendMessage(component);
			case CONSOLE -> audiences.console().sendMessage(component);
		}
	}

	@Override
	public void runAsConsole(@NotNull String command) {
		Bukkit.getScheduler().runTask(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
	}
}
