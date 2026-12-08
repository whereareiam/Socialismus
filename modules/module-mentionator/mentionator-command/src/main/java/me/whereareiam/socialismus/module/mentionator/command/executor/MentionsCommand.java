package me.whereareiam.socialismus.module.mentionator.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.mentionator.api.MentionatorService;
import me.whereareiam.socialismus.module.mentionator.api.model.tag.Tag;
import me.whereareiam.socialismus.module.mentionator.api.text.MentionatorMessages;
import me.whereareiam.socialismus.module.mentionator.api.type.Mode;
import me.whereareiam.socialismus.service.text.TextService;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code /socialismus mentions}: shows a player which tags notify them and which tags they may use, or with a mode
 * chooses which tags notify them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MentionsCommand {
	private final MentionatorService service;
	private final TextService texts;
	private final MentionatorMessages messages;

	@Definition("mentions")
	@Command("socialismus mentions [mode]")
	public void command(@NotNull SocialismusPlayer player, @Argument("mode") @Nullable Mode mode) {
		MentionatorMessages.Mentions mentions = messages.mentions();
		if (mode == null) {
			texts.messenger().send(player, mentions.overview(
					Value.nested(named(mentions, service.getMode(player.getUniqueId()))),
					tags(mentions, service.usableTags(player))
			));
			return;
		}

		service.setMode(player.getUniqueId(), mode);
		texts.messenger().send(player, mentions.changed(Value.nested(named(mentions, mode))));
	}

	private static Message named(MentionatorMessages.Mentions mentions, Mode mode) {
		return switch (mode) {
			case ALL -> mentions.modes().all();
			case DIRECT -> mentions.modes().direct();
			case NONE -> mentions.modes().none();
		};
	}

	private static Value tags(MentionatorMessages.Mentions mentions, List<Tag> tags) {
		if (tags.isEmpty()) return Value.nested(mentions.noTags());

		List<Value> listed = new ArrayList<>();
		for (Tag tag : tags) {
			if (!listed.isEmpty()) listed.add(Value.nested(mentions.separator()));
			listed.add(Value.nested(mentions.tag(tag.getId(), String.join(", ", tag.getWritten()))));
		}

		return Value.joined(listed);
	}
}
