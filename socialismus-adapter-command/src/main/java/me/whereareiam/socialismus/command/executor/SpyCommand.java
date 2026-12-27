package me.whereareiam.socialismus.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.command.suggestion.SpySuggestionProvider;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.spy.Spying;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SpyCommand {
	private final Spying spying;

	@Definition("spy")
	@Command("socialspy [subject] [detail]")
	public void command(
			@NotNull SocialismusPlayer player,
			@Nullable @Argument(value = "subject", suggestions = SpySuggestionProvider.SUBJECTS) String subject,
			@Nullable @Argument(value = "detail", suggestions = SpySuggestionProvider.DETAILS) String detail
	) {
		spying.toggle(player, subject, detail);
	}
}
