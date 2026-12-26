package me.whereareiam.socialismus.module.chatter.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.ChatterService;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /ask}: answers a question to its asker alone.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class AskCommand {
	private final ChatterService service;

	@Definition("ask")
	@Command("ask <question>")
	public void onCommand(@NotNull SocialismusPlayer player, @Argument("question") @Greedy String question) {
		service.ask(player, question);
	}
}
