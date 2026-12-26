package me.whereareiam.socialismus.module.warden.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.warden.api.OffenceService;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /socialismus forgive}: forgets the offences of a player.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ForgiveCommand {
	private final OffenceService service;
	private final WardenMessages messages;

	@Definition("forgive")
	@Command("socialismus forgive <player>")
	public void command(@NotNull SocialismusSender sender, @Argument(value = "player", suggestions = "players") @NotNull String player) {
		Message told = service.forgive(player)
				.map(offences -> messages.offences().forgiven(offences.getPlayer()))
				.orElseGet(() -> messages.offences().none(player));
		sender.send(told);
	}
}
