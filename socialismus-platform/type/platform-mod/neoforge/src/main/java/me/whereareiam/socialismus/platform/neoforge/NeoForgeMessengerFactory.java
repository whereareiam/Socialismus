package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.keystone.platform.neoforge.NeoForgeKeystone;
import me.whereareiam.keystone.platform.neoforge.NeoForgeText;
import me.whereareiam.semantica.Authority;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Begins Socialismus's messenger through Keystone's NeoForge platform, in Adventure's text as on every platform.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NeoForgeMessengerFactory implements MessengerFactory {
	private final Logger logger;

	@Override
	public @NotNull MessengerBuilder<SocialismusSender, Component, ?> begin() {
		return NeoForgeKeystone.<SocialismusSender, Component>messenger(NeoForgeText.ADVENTURE, logger, SenderRecipient::new);
	}

	@Override
	public @NotNull Authority authority() {
		return NeoForgeKeystone.authority();
	}
}
