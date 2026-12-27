package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.api.player.model.SessionIdentity;
import me.whereareiam.anvil.environment.yggdrasil.YggdrasilMock;
import org.jetbrains.annotations.NotNull;

import java.net.URI;

/**
 * Stands for Mojang's accounts on the networks of {@link Socialismus#accounts()}: a player who signs in keeps their
 * unique id when they rename, as offline players cannot. All networks of a run share it, so each account's name is used
 * by one journey only.
 */
public final class Accounts {
	private static final YggdrasilMock MOJANG = YggdrasilMock.start();

	private Accounts() {
	}

	/**
	 * Makes an account.
	 *
	 * @param name the player's name, which no other account has
	 * @return what the player signs in with
	 */
	@NotNull
	public static SessionIdentity create(@NotNull String name) {
		return MOJANG.register(name);
	}

	/**
	 * Renames an account, whose old name is free from then on.
	 *
	 * @param account the account
	 * @param name    the new name
	 * @return what the player signs in with from now on
	 */
	@NotNull
	public static SessionIdentity rename(@NotNull SessionIdentity account, @NotNull String name) {
		return MOJANG.rename(account.uniqueId(), name);
	}

	@NotNull
	static URI sessionServer() {
		return MOJANG.sessionServer();
	}
}
