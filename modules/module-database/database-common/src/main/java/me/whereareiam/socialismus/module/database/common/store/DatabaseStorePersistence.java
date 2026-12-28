package me.whereareiam.socialismus.module.database.common.store;

import me.whereareiam.dialectica.adapter.jdbi.entity.EntityAccess;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StorePersistence;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.ENTRY_VALUE;
import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.EXPIRES_AT;
import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.FORGET_AT;
import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.STORE_NAME;
import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.VERSION_ORIGIN;
import static me.whereareiam.socialismus.module.database.common.store.StoreEntryEntityColumns.VERSION_TIME;

/**
 * Keeps Socialismus's persistent stores in the table of {@link StoreSchema}, one row per key: its
 * newest change, a value or a removal. Every load and save runs on a thread of its own, in the order asked, so no server
 * thread waits for the database; loading a store deletes its rows that may be forgotten.
 */
public final class DatabaseStorePersistence implements StorePersistence, AutoCloseable {
	private final EntityAccess<StoreEntryEntity> rows;
	private final Clock clock;
	private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
		Thread thread = new Thread(runnable, "SocialismusDatabase stores");
		thread.setDaemon(true);
		return thread;
	});

	/**
	 * Keeps the stores in a database whose {@link StoreSchema} is installed.
	 *
	 * @param rows  the access to the table's rows
	 * @param clock the clock expiry is judged by
	 */
	public DatabaseStorePersistence(@NotNull EntityAccess<StoreEntryEntity> rows, @NotNull Clock clock) {
		this.rows = rows;
		this.clock = clock;
	}

	@Override
	public @NotNull CompletableFuture<List<StoreChange>> load(@NotNull String store) {
		return CompletableFuture.supplyAsync(() -> loaded(store, clock.instant()), executor);
	}

	@Override
	public @NotNull CompletableFuture<Void> save(@NotNull String store, @NotNull StoreChange change) {
		return CompletableFuture.runAsync(() -> saveNewest(StoreEntryEntity.of(store, change)), executor);
	}

	/**
	 * Finishes what was asked before, then stops the thread.
	 */
	@Override
	public void close() throws InterruptedException {
		executor.shutdown();
		executor.awaitTermination(10, TimeUnit.SECONDS);
	}

	private List<StoreChange> loaded(String store, Instant now) {
		rows.delete(STORE_NAME.is(store).and(FORGET_AT.atMost(now)));

		return rows.query(STORE_NAME.is(store)).list().stream().map(StoreEntryEntity::change).toList();
	}

	// Another server may write the same database, so the row's version is compared where the row is.
	private void saveNewest(StoreEntryEntity row) {
		if (rows.insertIfAbsent(row)) return;

		rows.update(row.storeName(), row.entryKey())
				.set(ENTRY_VALUE, row.entryValue())
				.set(EXPIRES_AT, row.expiresAt())
				.set(VERSION_TIME, row.versionTime())
				.set(VERSION_ORIGIN, row.versionOrigin())
				.set(FORGET_AT, row.forgetAt())
				.when(VERSION_TIME.below(row.versionTime())
						.or(VERSION_TIME.is(row.versionTime()).and(VERSION_ORIGIN.below(row.versionOrigin()))))
				.execute();
	}
}
