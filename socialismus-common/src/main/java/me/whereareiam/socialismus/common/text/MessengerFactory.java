package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.common.configura.Conditions;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.TagPolicy;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Starts Socialismus's messenger through the Keystone of the platform it runs on.
 */
public interface MessengerFactory {
	/**
	 * Builds a messenger to Socialismus's senders.
	 *
	 * @param semantica      the texts
	 * @param policy         the tags the texts may hold
	 * @param fallback       the language of the console and of texts missing in a player's language
	 * @param clientLanguage whether a player's client language comes before the fallback
	 * @param conditions     read who sees a part of a display file's entry
	 * @return the messenger
	 */
	@NotNull Messenger<SocialismusSender, Component> create(
			@NotNull Semantica semantica,
			@NotNull TagPolicy policy,
			@NotNull Locale fallback,
			boolean clientLanguage,
			@NotNull Conditions conditions
	);
}
