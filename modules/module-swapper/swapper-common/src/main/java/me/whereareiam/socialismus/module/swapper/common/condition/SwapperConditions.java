package me.whereareiam.socialismus.module.swapper.common.condition;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.SwapperService;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The swappers with their lists bound: when Swapper is enabled and again after every reload. Before they are bound,
 * there is none.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SwapperConditions implements SwapperService, EventListener {
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Provider<List<Swapper>> loaded;

	private volatile SwapperSet current = SwapperSet.empty();

	/**
	 * Returns the swappers as they are bound now.
	 *
	 * @return the swappers, none before Swapper is enabled
	 */
	public @NotNull SwapperSet current() {
		return current;
	}

	@Override
	public @NotNull List<Swapper> swappers() {
		return current.list();
	}

	@Override
	public @NotNull List<Swapper> usableSwappers(@NotNull SocialismusPlayer player) {
		return current.usable(player);
	}

	/**
	 * Binds the lists of the swappers, replacing those bound before.
	 *
	 * @throws ConditionException when a list cannot be bound; it names the path, and the previous lists stay
	 */
	public synchronized void bind() {
		SwapperSet previous = current;
		current = SwapperSet.bind(conditions, texts, loaded.get());
		previous.close();
	}

	/**
	 * Closes every list, so nothing is swapped until they are bound again.
	 */
	public synchronized void close() {
		current.close();
		current = SwapperSet.empty();
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		try {
			bind();
		} catch (ConditionException exception) {
			Logger.severe("Keeping the swappers as they were: %s", exception.getMessage());
		}
	}
}
