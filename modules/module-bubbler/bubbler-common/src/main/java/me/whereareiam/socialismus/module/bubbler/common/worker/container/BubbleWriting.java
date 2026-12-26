package me.whereareiam.socialismus.module.bubbler.common.worker.container;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.BubbleMessage;
import me.whereareiam.socialismus.module.bubbler.api.type.ActivatorType;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

/**
 * Hands the text of a bubble raised by {@code /socialismus bubble} to the {@link Writings}, once it is read with its
 * style and before it is broken into lines. A bubble raised by a chat message shows what already went through there.
 */
@Singleton
public class BubbleWriting {
	private final Writings writings;

	@Inject
	public BubbleWriting(@NotNull WorkerProcessor<BubbleMessage> workerProcessor, @NotNull Writings writings) {
		this.writings = writings;

		workerProcessor.addWorker(new Worker<>(this::process, 140, true, false));
	}

	BubbleMessage process(BubbleMessage message) {
		if (message.getActivatorType() != ActivatorType.COMMAND) return message;

		if (writings.process(BubbleMessage.PLACE, message).isRefused()) message.setCancelled(true);

		return message;
	}
}
