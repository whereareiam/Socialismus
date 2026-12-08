package me.whereareiam.socialismus.platform.paper.actor.player;

import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.bukkit.common.AbstractBukkitPlayerBase;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Abstract base class for all Paper SocialismusPlayer implementations.
 * Provides Paper-specific functionality for wrapping Bukkit Players.
 * <p>
 * Shared Bukkit-only player logic lives in {@link AbstractBukkitPlayerBase}.
 */
@Getter
public abstract class AbstractPaperSocialismusPlayer extends AbstractBukkitPlayerBase {

	/**
	 * Creates a new AbstractPaperSocialismusPlayer wrapping a Bukkit actor.
	 *
	 * @param paperPlayer The Bukkit actor to wrap
	 * @param messenger Socialismus's messenger, which sends the sender's texts
	 */
	protected AbstractPaperSocialismusPlayer(@NotNull Player paperPlayer, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(paperPlayer, messenger);
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		bukkitPlayer.sendMessage(message);
	}

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return bukkitPlayer.hasPermission(permission);
	}

	@Override
	@NotNull
	public Audience getAudience() {
		return bukkitPlayer;
	}

	@Override
	public void setChatCompletions(@NotNull Collection<String> completions) {
		bukkitPlayer.setCustomChatCompletions(completions);
	}
}
