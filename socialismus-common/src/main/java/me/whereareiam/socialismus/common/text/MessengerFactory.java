package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Starts Socialismus's messenger through the Keystone of the platform it runs on.
 */
@FunctionalInterface
public interface MessengerFactory {
	/**
	 * Begins a messenger to Socialismus's senders, which {@link DefaultTextService} gives its texts, languages,
	 * placeholders and conditions, the same on every platform.
	 *
	 * @return the builder, with what only the platform knows
	 */
	@NotNull MessengerBuilder<SocialismusSender, Component, ?> begin();
}
