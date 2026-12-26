package me.whereareiam.socialismus.module.mentionator.common.completion;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.mentionator.api.MentionatorService;
import me.whereareiam.socialismus.module.mentionator.api.model.config.MentionatorSettings;
import me.whereareiam.socialismus.module.mentionator.api.model.tag.Tag;
import me.whereareiam.socialismus.module.mentionator.common.tagging.Candidate;
import me.whereareiam.socialismus.module.mentionator.common.tagging.Candidates;
import me.whereareiam.socialismus.module.mentionator.common.tagging.Form;
import me.whereareiam.socialismus.service.completion.ChatCompletionSource;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The tags a player may use, to complete as they type in chat: a literal tag such as {@code @everyone} as it is
 * written, and a tag naming a player or a value with each name or value it may name. Bare forms are left to the
 * client, which completes names by itself.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class TagCompletions implements ChatCompletionSource {
	private final MentionatorService service;
	private final Candidates candidates;
	private final Provider<MentionatorSettings> settings;

	@Override
	public @NotNull Collection<String> words(@NotNull SocialismusPlayer player) {
		return completions(player, service.usableTags(player), candidates.all(), isSelfAllowed());
	}

	/**
	 * Returns the completions of a player: each form of each tag they may use, with the names or values it may name.
	 *
	 * @param player the player
	 * @param tags   the tags they may use
	 * @param all    the candidates
	 * @param self   whether players may tag themselves
	 * @return the completions, in order
	 */
	static @NotNull List<String> completions(@NotNull SocialismusPlayer player, @NotNull List<Tag> tags, @NotNull List<Candidate> all, boolean self) {
		Set<String> completions = new LinkedHashSet<>();
		for (Tag tag : tags) {
			for (String written : tag.getWritten()) {
				Form form = Form.of(written);
				if (!form.namesValue()) {
					completions.add(written);
					continue;
				}
				if (form.bare()) continue;

				for (Candidate candidate : all) {
					if (!self && candidate.player().getUniqueId().equals(player.getUniqueId())) continue;

					String value = form.username() ? candidate.player().getUsername() : candidate.values().get(form.placeholder());
					if (value == null || value.isBlank()) continue;

					completions.add(form.prefix() + value + form.suffix());
				}
			}
		}

		return new ArrayList<>(completions);
	}

	private boolean isSelfAllowed() {
		MentionatorSettings.Limits limits = settings.get().getLimits();

		return limits != null && limits.isSelf();
	}
}
