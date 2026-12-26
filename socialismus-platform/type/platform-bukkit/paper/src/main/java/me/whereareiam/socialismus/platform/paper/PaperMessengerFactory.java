package me.whereareiam.socialismus.platform.paper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.common.configura.Conditions;
import me.whereareiam.keystone.platform.paper.PaperKeystone;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.TagPolicy;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Builds Socialismus's messenger through Keystone's Paper platform, with Paper's own Adventure.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PaperMessengerFactory implements MessengerFactory {
	private final Plugin plugin;

	@Override
	public @NotNull Messenger<SocialismusSender, Component> create(
			@NotNull Semantica semantica,
			@NotNull TagPolicy policy,
			@NotNull Locale fallback,
			boolean clientLanguage,
			@NotNull Conditions conditions
	) {
		return PaperKeystone.<SocialismusSender>messenger(plugin, SenderRecipient::new)
				.semantica(semantica)
				.policy(policy)
				.languages(languages -> languages.fallback(fallback).clientLanguage(clientLanguage))
				.conditions(conditions)
				.build();
	}
}
