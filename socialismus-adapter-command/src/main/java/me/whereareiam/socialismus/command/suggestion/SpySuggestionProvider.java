package me.whereareiam.socialismus.command.suggestion;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.spy.SpySubject;
import me.whereareiam.socialismus.service.spy.Spying;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

/**
 * Completes what a player may spy on, and the parts of it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class SpySuggestionProvider {
	public static final String SUBJECTS = "spySubjects";
	public static final String DETAILS = "spyDetails";

	private final Spying spying;

	@Suggestions(SUBJECTS)
	public Collection<String> subjects(@NotNull CommandContext<SocialismusSender> context) {
		return open(context).stream().map(SpySubject::id).toList();
	}

	@Suggestions(DETAILS)
	public Collection<String> details(@NotNull CommandContext<SocialismusSender> context) {
		String chosen = context.getOrDefault("subject", "");

		return open(context).stream()
				.filter(subject -> subject.id().equalsIgnoreCase(chosen))
				.flatMap(subject -> subject.details().stream())
				.toList();
	}

	private Collection<SpySubject> open(CommandContext<SocialismusSender> context) {
		return context.sender() instanceof SocialismusPlayer player ? spying.open(player) : List.of();
	}
}
