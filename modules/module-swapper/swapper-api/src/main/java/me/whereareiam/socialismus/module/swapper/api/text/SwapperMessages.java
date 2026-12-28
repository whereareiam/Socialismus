package me.whereareiam.socialismus.module.swapper.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Swapper tells players, in {@code modules/swapper/languages/<language>.yml}. Why a swapper's conditions
 * refused a player is under {@code swapper.denied.}, before Socialismus's {@code socialismus.conditions.denied.}.
 */
@Messages("swapper")
public interface SwapperMessages {
	Catalogs catalog();

	Denied denied();

	/**
	 * What a catalog says beside the lines of its file.
	 */
	interface Catalogs {
		@Default("{@socialismus.messages.prefix}<white>There is nothing here you can write.</white>")
		Message empty();

		@Default("<gray>Click to write <white>{written}</white>")
		Message write(String written);
	}

	/**
	 * Why a swapper's conditions refused the player who wrote what it swaps.
	 */
	interface Denied {
		Permission permission();

		World world();

		Server server();

		Cooldown cooldown();
	}

	interface Permission {
		@Default("{@socialismus.messages.prefix}<white>You may not use <gray>{written}</gray>.</white>")
		Message missing(String written);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}<white><gray>{written}</gray> only works in <gray>{worlds}</gray>.</white>")
		Message outside(String written, String worlds);

		@Default("{@socialismus.messages.prefix}<white><gray>{written}</gray> does not work in <gray>{world}</gray>.</white>")
		Message inside(String written, String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}<white><gray>{written}</gray> only works on <gray>{servers}</gray>.</white>")
		Message outside(String written, String servers);

		@Default("{@socialismus.messages.prefix}<white><gray>{written}</gray> does not work on <gray>{server}</gray>.</white>")
		Message inside(String written, String server);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}<white>Wait <gray>{remaining}</gray> before using <gray>{written}</gray> again.</white>")
		Message waiting(String written, String remaining);
	}
}
