package me.whereareiam.socialismus.store;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Keeps the values of persistent stores across restarts, offered by a module through {@link Stores#addPersistence},
 * as SocialismusDatabase does in its database. A store loads its changes once when persistence is offered and saves
 * every later one in the background, whichever server made it, so no read waits for it.
 */
public interface StorePersistence {
	/**
	 * Loads the last change of every key of a store, removals included, apart from those that may be forgotten.
	 *
	 * @param store the store's name, such as {@code mentionator:modes}
	 * @return the changes, one per key
	 */
	@NotNull CompletableFuture<List<StoreChange>> load(@NotNull String store);

	/**
	 * Saves a change in place of the one its key had, unless that one is newer. Servers that share a database each
	 * save the same change, in any order.
	 *
	 * @param store  the store's name
	 * @param change the change, a value or a removal
	 * @return completion of the save
	 */
	@NotNull CompletableFuture<Void> save(@NotNull String store, @NotNull StoreChange change);
}
