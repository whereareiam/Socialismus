package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.common.configura.Conditions;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.neoforge.NeoForgeKeystone;
import me.whereareiam.keystone.platform.neoforge.NeoForgeText;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.TagPolicy;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.Locale;

/**
 * Builds Socialismus's messenger through Keystone's NeoForge platform, in Adventure's text as on every platform.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NeoForgeMessengerFactory implements MessengerFactory {
	private final Logger logger;

	@Override
	public @NotNull Messenger<SocialismusSender, Component> create(
			@NotNull Semantica semantica,
			@NotNull TagPolicy policy,
			@NotNull Locale fallback,
			boolean clientLanguage,
			@NotNull Conditions conditions
	) {
		return NeoForgeKeystone.<SocialismusSender, Component>messenger(NeoForgeText.ADVENTURE, logger, SenderRecipient::new)
				.semantica(semantica)
				.policy(policy)
				.languages(languages -> languages.fallback(fallback).clientLanguage(clientLanguage))
				.conditions(conditions)
				.build();
	}
}
