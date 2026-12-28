package me.whereareiam.socialismus.store;

import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Carries the changes of replicated stores between the servers, offered by a module through
 * {@link Stores#addReplication}, as SocialismusNetwork does over its transport. Each server's store keeps the newest
 * change of every key, so a replication may deliver them in any order and more than once.
 */
public interface StoreReplication {
	/**
	 * Starts sharing one store: hands the receiver the changes the other servers know, removals included, and from
	 * then on each one they make.
	 *
	 * @param store    the store's name, such as {@code mentionator:modes}
	 * @param receiver takes the other servers' changes, on any thread
	 * @return where this server's changes go out
	 */
	@NotNull Shared share(@NotNull String store, @NotNull Consumer<StoreChange> receiver);

	/**
	 * A store that is shared.
	 */
	@FunctionalInterface
	interface Shared {
		/**
		 * Sends a change to every server in the background, those that are offline now included once they are back. A
		 * change older than one the servers know changes nothing.
		 *
		 * @param change the change
		 */
		void send(@NotNull StoreChange change);
	}
}
