package me.whereareiam.socialismus.platform.bukkit;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.common.configura.Conditions;
import me.whereareiam.keystone.platform.bukkit.BukkitKeystone;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.TagPolicy;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Builds Socialismus's messenger through Keystone's Bukkit platform, over the audiences Socialismus already holds.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class BukkitMessengerFactory implements MessengerFactory {
	private final Plugin plugin;
	private final Provider<BukkitAudiences> audiences;

	@Override
	public @NotNull Messenger<SocialismusSender, Component> create(
			@NotNull Semantica semantica,
			@NotNull TagPolicy policy,
			@NotNull Locale fallback,
			boolean clientLanguage,
			@NotNull Conditions conditions
	) {
		return BukkitKeystone.<SocialismusSender>messenger(plugin, audiences.get(), SenderRecipient::new)
				.semantica(semantica)
				.policy(policy)
				.languages(languages -> languages.fallback(fallback).clientLanguage(clientLanguage))
				.conditions(conditions)
				.build();
	}
}
