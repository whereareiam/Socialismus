package me.whereareiam.socialismus.module.warden.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.model.offence.Offences;
import me.whereareiam.socialismus.store.StoreKey;

import java.util.UUID;

/**
 * The stores Warden keeps its state in: shared by every server with SocialismusNetwork, and kept over restarts with
 * SocialismusDatabase; without them it stays in this server's memory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WardenStores {
	/**
	 * The offences of each player, forgotten after {@code forgetAfter}.
	 */
	public static final StoreKey<UUID, Offences> OFFENCES = StoreKey.of("warden:offences", UUID.class, Offences.class)
			.replicated()
			.persistent();
}
