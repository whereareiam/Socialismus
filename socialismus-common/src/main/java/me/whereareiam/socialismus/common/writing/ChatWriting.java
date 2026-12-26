package me.whereareiam.socialismus.common.writing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

/**
 * Hands what players write in chat to the {@link Writings}: after the chat is chosen, the text read with its style
 * and the players of this server known, before the chat's {@code reaches} chooses recipients. A refusal is final, so
 * no other chat takes the message. The message of a sender hosted on another server went through there.
 */
@Singleton
public class ChatWriting {
	private static final int PRIORITY = 90;

	private final Writings writings;

	@Inject
	public ChatWriting(@NotNull WorkerProcessor<ChatMessage> workerProcessor, @NotNull Writings writings) {
		this.writings = writings;

		writings.addPlace(ChatMessage.PLACE);
		workerProcessor.addWorker(new Worker<>(this::process, PRIORITY, true, false));
	}

	ChatMessage process(ChatMessage message) {
		if (!message.getSender().isHostedHere() || message.getChat() == null || message.getContent() == null) return message;

		if (writings.process(ChatMessage.PLACE, message).isRefused()) message.setCancelled(true);

		return message;
	}
}
