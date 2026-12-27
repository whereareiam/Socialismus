package me.whereareiam.socialismus.module.dialogue.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.dialogue.api.DialogueService;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class UnreadCommand {
	private static final String SENDERS = "dialogueUnread";

	private final DialogueService dialogueService;

	@Definition("unread")
	@Command("unread [player]")
	public void onCommand(
			SocialismusPlayer sender,
			@Argument(value = "player", suggestions = SENDERS) @Nullable String partner
	) {
		// Without a player, the command shows who wrote.
		if (partner == null) {
			dialogueService.showUnread(sender);
			return;
		}

		dialogueService.open(sender, partner);
	}

	/**
	 * Completes the names of those whose messages wait for the player.
	 */
	@Suggestions(SENDERS)
	public CompletableFuture<List<String>> senders(@NotNull CommandContext<SocialismusSender> context) {
		if (!(context.sender() instanceof SocialismusPlayer player)) return CompletableFuture.completedFuture(List.of());

		return dialogueService.unread(player)
				.thenApply(unread -> unread.stream().map(conversation -> conversation.getPartner().getName()).toList());
	}
}
