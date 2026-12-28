package me.whereareiam.socialismus.module.database.common.store;

import me.whereareiam.dialectica.entity.annotation.Column;
import me.whereareiam.dialectica.entity.annotation.Id;
import me.whereareiam.dialectica.entity.annotation.Length;
import me.whereareiam.dialectica.entity.annotation.Nullable;
import me.whereareiam.dialectica.entity.annotation.Table;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreVersion;

import java.time.Instant;

/**
 * The last change to a key of one of Socialismus's persistent stores: every store shares the table, its rows told
 * apart by the store's name.
 *
 * @param storeName     the store's name, such as {@code mentionator:modes}
 * @param entryKey      the key's text
 * @param entryValue    the value as JSON, JSON's {@code null} for a removal
 * @param expiresAt     when the value expires; {@code null} never
 * @param versionTime   when the change was made, in microseconds since the epoch; {@code 0} before rows had versions
 * @param versionOrigin the Socialismus that made it
 * @param forgetAt      when the row can go; {@code null} never
 */
@Table("socialismus_store_entries")
public record StoreEntryEntity(
		@Id @Length(128) @Column("store_name") String storeName,
		@Id @Length(255) @Column("entry_key") String entryKey,
		@Column("entry_value") String entryValue,
		@Nullable @Column("expires_at") Instant expiresAt,
		@Column("version_time") long versionTime,
		@Length(64) @Column("version_origin") String versionOrigin,
		@Nullable @Column("forget_at") Instant forgetAt
) {
	private static final String REMOVED = "null";

	static StoreEntryEntity of(String store, StoreChange change) {
		return new StoreEntryEntity(
				store,
				change.key(),
				change.value() == null ? REMOVED : change.value(),
				change.expiresAt(),
				change.version().time(),
				change.version().origin(),
				change.forgetAt()
		);
	}

	StoreChange change() {
		String value = entryValue.equals(REMOVED) ? null : entryValue;

		return new StoreChange(entryKey, value, new StoreVersion(versionTime, versionOrigin), expiresAt, forgetAt);
	}
}
