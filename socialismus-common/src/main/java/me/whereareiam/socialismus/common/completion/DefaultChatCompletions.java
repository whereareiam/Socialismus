package me.whereareiam.socialismus.common.completion;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.completion.ChatCompletionSource;
import me.whereareiam.socialismus.service.completion.ChatCompletions;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Joins the words of every source and remembers what each player was offered, so a client is told only when its words
 * changed. {@link ChatCompletionLifecycle} decides when it asks.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultChatCompletions implements ChatCompletions, EventListener {
	private final PlayerRegistry players;

	private final List<ChatCompletionSource> sources = new CopyOnWriteArrayList<>();
	private final Set<ChatCompletionSource> failing = ConcurrentHashMap.newKeySet();
	private final Map<UUID, Set<String>> offered = new HashMap<>();

	@Override
	public void add(@NotNull ChatCompletionSource source) {
		sources.add(source);
	}

	@Override
	public void remove(@NotNull ChatCompletionSource source) {
		sources.remove(source);
		failing.remove(source);
	}

	/**
	 * Offers every player this server hosts the words of the sources as they are now.
	 */
	public void refresh() {
		players.getPlayers().forEach(this::offer);
	}

	/**
	 * Takes the offered words back from every player.
	 */
	public synchronized void clear() {
		for (SocialismusPlayer player : players.getPlayers())
			if (offered.containsKey(player.getUniqueId())) player.setChatCompletions(List.of());

		offered.clear();
	}

	@SocialisticEvent
	public synchronized void onAdded(SocialismusPlayerAddedEvent event) {
		// A client that joins knows no words, whatever was offered to it before.
		offered.remove(event.getPlayer().getUniqueId());
		offer(event.getPlayer());
	}

	@SocialisticEvent
	public synchronized void onRemoved(SocialismusPlayerRemovedEvent event) {
		offered.remove(event.getPlayer().getUniqueId());
	}

	/**
	 * Offers the words again after a reload, once the modules have rebuilt what their sources answer from.
	 */
	@SocialisticEvent(EventOrder.HIGHEST)
	public void onReloaded(PluginReloadedEvent event) {
		refresh();
	}

	private synchronized void offer(SocialismusPlayer player) {
		Set<String> words = new LinkedHashSet<>();
		for (ChatCompletionSource source : sources) words.addAll(ask(source, player));
		if (words.equals(offered.getOrDefault(player.getUniqueId(), Set.of()))) return;

		player.setChatCompletions(List.copyOf(words));
		if (words.isEmpty()) offered.remove(player.getUniqueId());
		else offered.put(player.getUniqueId(), words);
	}

	// A source that fails leaves the others' words in place; it is logged once until it answers again.
	private Collection<String> ask(ChatCompletionSource source, SocialismusPlayer player) {
		try {
			Collection<String> words = source.words(player);
			failing.remove(source);

			return words;
		} catch (RuntimeException failure) {
			if (failing.add(source)) Logger.severe(failure, "Could not get the chat completions of %s", source.getClass().getName());

			return List.of();
		}
	}
}
