package me.whereareiam.socialismus.platform.paper;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.keystone.platform.paper.PaperKeystone;
import me.whereareiam.semantica.Authority;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Begins Socialismus's messenger through Keystone's Paper platform, with Paper's own Adventure.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PaperMessengerFactory implements MessengerFactory {
	private final Plugin plugin;

	@Override
	public @NotNull MessengerBuilder<SocialismusSender, Component, ?> begin() {
		return PaperKeystone.<SocialismusSender>messenger(plugin, SenderRecipient::new);
	}

	@Override
	public @NotNull Authority authority() {
		return PaperKeystone.authority();
	}
}
