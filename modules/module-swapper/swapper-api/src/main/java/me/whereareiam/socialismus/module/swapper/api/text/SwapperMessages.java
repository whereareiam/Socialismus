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
		@Default("{@socialismus.messages.prefix}There is <bad>nothing</bad> here you can write.")
		Message empty();

		@Default("<soft>Click to write</soft> <name>{written}</name>")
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
		@Default("{@socialismus.messages.prefix}You <bad>may not use</bad> the emoji <name>{written}</name>.")
		Message missing(String written);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}The emoji <name>{written}</name> works <bad>only</bad> in <name>{worlds}</name>.")
		Message outside(String written, String worlds);

		@Default("{@socialismus.messages.prefix}The emoji <name>{written}</name> does <bad>not work</bad> in <name>{world}</name>.")
		Message inside(String written, String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}The emoji <name>{written}</name> works <bad>only</bad> on <name>{servers}</name>.")
		Message outside(String written, String servers);

		@Default("{@socialismus.messages.prefix}The emoji <name>{written}</name> does <bad>not work</bad> on <name>{server}</name>.")
		Message inside(String written, String server);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}Wait <number>{remaining}</number> before you use <name>{written}</name> again.")
		Message waiting(String written, String remaining);
	}
}
