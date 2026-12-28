package me.whereareiam.socialismus.platform.velocity;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.keystone.platform.velocity.VelocityKeystone;
import me.whereareiam.semantica.Authority;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.common.text.SenderRecipient;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Begins Socialismus's messenger through Keystone's Velocity platform, with Velocity's own Adventure.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class VelocityMessengerFactory implements MessengerFactory {
	private final ProxyServer server;
	private final VelocitySocialismus plugin;
	private final Logger logger;

	@Override
	public @NotNull MessengerBuilder<SocialismusSender, Component, ?> begin() {
		return VelocityKeystone.<SocialismusSender>messenger(server, plugin, logger, SenderRecipient::new);
	}

	@Override
	public @NotNull Authority authority() {
		return VelocityKeystone.authority();
	}
}
