package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.Recipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * A sender as Keystone sees it.
 *
 * @param sender the sender
 */
public record SenderRecipient(@NotNull SocialismusSender sender) implements Recipient {
	@Override
	public @NotNull String name() {
		return sender.getUsername();
	}

	@Override
	public @NotNull Optional<UUID> uniqueId() {
		return sender.isConsole() ? Optional.empty() : Optional.of(sender.getUniqueId());
	}

	@Override
	public @NotNull Optional<Locale> clientLanguage() {
		return sender.getLanguage();
	}

	@Override
	public @NotNull Audience audience() {
		return sender.getAudience();
	}

	@Override
	public boolean isConsole() {
		return sender.isConsole();
	}
}
