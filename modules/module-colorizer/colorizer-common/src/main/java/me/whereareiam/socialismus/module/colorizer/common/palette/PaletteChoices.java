package me.whereareiam.socialismus.module.colorizer.common.palette;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * Keeps which palette each player chose: on every server with SocialismusNetwork and over restarts with
 * SocialismusDatabase, in this server's memory without them.
 */
@Singleton
public class PaletteChoices {
	private static final StoreKey<UUID, Choice> CHOICES = StoreKey.of("colorizer:choices", UUID.class, Choice.class)
			.replicated()
			.persistent();

	private final Store<UUID, Choice> choices;

	/**
	 * Opens the store with the module, so the choices made on other servers are here before a player's first message.
	 *
	 * @param stores the stores
	 */
	@Inject
	public PaletteChoices(@NotNull Stores stores) {
		this.choices = stores.of(CHOICES);
	}

	public @NotNull Optional<Choice> of(@NotNull UUID player) {
		return choices.get(player);
	}

	public void put(@NotNull UUID player, @NotNull Choice choice) {
		choices.put(player, choice);
	}

	public void remove(@NotNull UUID player) {
		choices.remove(player);
	}

	/**
	 * What a player writes in.
	 *
	 * @param palette the palette's id
	 * @param given   whether it was given to them, so its {@code requires} do not count
	 */
	public record Choice(@NotNull String palette, boolean given) {
	}
}
