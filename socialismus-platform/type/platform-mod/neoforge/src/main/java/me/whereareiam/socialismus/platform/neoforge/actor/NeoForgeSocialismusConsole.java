package me.whereareiam.socialismus.platform.neoforge.actor;

import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.socialismus.model.sender.AbstractSocialismusSender;
import me.whereareiam.socialismus.model.sender.SocialismusConsole;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import org.jetbrains.annotations.NotNull;

/**
 * A command source that is no player, with the source for the way back to the game.
 */
@Getter
public final class NeoForgeSocialismusConsole extends AbstractSocialismusSender implements SocialismusConsole {
	private final @NotNull CommandSourceStack source;

	NeoForgeSocialismusConsole(@NotNull CommandSourceStack source, @NotNull Messenger<SocialismusSender, Component> messenger) {
		super(messenger);
		this.source = source;
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		getAudience().sendMessage(message);
	}

	@Override
	public @NotNull Audience getAudience() {
		return MinecraftServerAudiences.of(source.getServer()).audience(source);
	}
}
