package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.semantica.Authority;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * What Socialismus's texts take from the Keystone of the platform it runs on.
 */
public interface MessengerFactory {
	/**
	 * Begins a messenger to Socialismus's senders, which {@link DefaultTextService} gives its texts, languages,
	 * placeholders and conditions, the same on every platform.
	 *
	 * @return the builder, with what only the platform knows
	 */
	@NotNull MessengerBuilder<SocialismusSender, Component, ?> begin();

	/**
	 * Returns the translations of a network's plugin on this platform, which win over Socialismus's own texts and
	 * language files for every key they have.
	 *
	 * @return the authority, which answers nothing while no plugin registered one
	 */
	@NotNull Authority authority();
}
