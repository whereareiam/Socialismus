package me.whereareiam.socialismus.common.writing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.Written;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Takes texts through the handlers, step after step. A handler that fails at a step that protects others refuses the
 * text, since nobody knows what it would have found; elsewhere the text goes on without it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultWritings implements Writings {
	private static final Comparator<WritingHandler> ORDER =
			Comparator.comparing(WritingHandler::step).thenComparingInt(WritingHandler::order);

	private final ChatMessages messages;
	private final Set<WritingPlace<?>> places = ConcurrentHashMap.newKeySet();

	private volatile List<WritingHandler> handlers = List.of();

	@Override
	public void addPlace(@NotNull WritingPlace<?> place) {
		places.add(place);
	}

	@Override
	public void removePlace(@NotNull WritingPlace<?> place) {
		places.remove(place);
	}

	@Override
	public @NotNull Collection<WritingPlace<?>> places() {
		return Set.copyOf(places);
	}

	@Override
	public synchronized void add(@NotNull WritingHandler handler) {
		List<WritingHandler> changed = new ArrayList<>(handlers);
		changed.add(handler);
		// Handlers of the same step and order keep the order they were added in.
		changed.sort(ORDER);
		handlers = List.copyOf(changed);
	}

	@Override
	public synchronized void remove(@NotNull WritingHandler handler) {
		handlers = handlers.stream().filter(added -> added != handler).toList();
	}

	@Override
	public <T extends Written> @NotNull Writing process(@NotNull WritingPlace<T> place, @NotNull T written) {
		Writing writing = new Writing(place, written);
		for (WritingHandler handler : handlers) {
			handle(handler, writing);
			if (writing.isRefused()) break;
		}

		return writing;
	}

	private void handle(WritingHandler handler, Writing writing) {
		try {
			handler.handle(writing);
		} catch (RuntimeException failure) {
			Logger.severe(failure, "%s could not handle a text at the step %s", handler.getClass().getName(), handler.step());
			if (handler.step().isCheck() && !writing.isRefused()) writing.refuse(messages.unchecked());
		}
	}
}
