package me.whereareiam.socialismus.module.database.common.store;

import me.whereareiam.dialectica.Dialectica;
import me.whereareiam.dialectica.schema.ColumnDefinition;
import me.whereareiam.dialectica.schema.Schema;
import me.whereareiam.dialectica.schema.change.AddColumn;
import me.whereareiam.dialectica.schema.type.ColumnType;
import me.whereareiam.socialismus.module.database.api.schema.DatabaseSchema;
import me.whereareiam.strata.adapter.database.connection.DatabaseContext;
import me.whereareiam.strata.adapter.database.dialectica.SchemaMigration;
import me.whereareiam.strata.migration.Migration;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * The table of Socialismus's persistent stores, which SocialismusDatabase installs for them.
 */
public final class StoreSchema implements DatabaseSchema {
	private static final String TABLE = "socialismus_store_entries";

	@Override
	public @NotNull String stream() {
		return "socialismus/stores";
	}

	@Override
	public @NotNull Schema schema() {
		return Schema.of(Dialectica.entity(StoreEntryEntity.class).table());
	}

	@Override
	public @NotNull List<Migration<DatabaseContext>> migrations() {
		return List.of(
				SchemaMigration.of(1, "versions",
						new AddColumn(TABLE, ColumnDefinition.builder("version_time", ColumnType.bigint()).notNull().defaultValue(0).build()),
						new AddColumn(TABLE, ColumnDefinition.builder("version_origin", ColumnType.varchar(64)).notNull().defaultValue("").build()),
						new AddColumn(TABLE, ColumnDefinition.builder("forget_at", ColumnType.instant()).build())
				),
				// One origin per database, so servers whose databases hold different old values agree on one of them.
				new Migration<>(2, "origin-of-old-values", database -> database.update(
						"UPDATE " + TABLE + " SET version_origin = ?, forget_at = expires_at WHERE version_origin = ''",
						UUID.randomUUID().toString()))
		);
	}
}
