package me.whereareiam.socialismus.module.warden.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.warden.api.OffenceService;
import me.whereareiam.socialismus.module.warden.api.model.offence.Offences;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /socialismus offences}: shows which rules a player broke, how often and when last.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class OffencesCommand {
	private final OffenceService service;
	private final WardenMessages messages;

	@Definition("offences")
	@Command("socialismus offences <player>")
	public void command(@NotNull SocialismusSender sender, @Argument(value = "player", suggestions = "players") @NotNull String player) {
		Offences offences = service.find(player).orElse(null);
		if (offences == null) {
			sender.send(messages.offences().none(player));
			return;
		}

		sender.send(messages.offences().header(offences.getPlayer()));
		offences.getRules().forEach((rule, times) -> sender.send(messages.offences().rule(rule, times.size(), times.getLast())));
	}
}
