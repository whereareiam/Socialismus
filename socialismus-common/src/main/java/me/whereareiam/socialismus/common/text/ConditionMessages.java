package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * Why a condition refused a player, by its reason, in {@code languages/<language>/socialismus/conditions.yml}: the texts every
 * feature falls back to when its own prefix, such as {@code socialismus.chat.denied.*}, has none. A {@code requires:} line pulls
 * one in as {@code {@socialismus.conditions.denied.world.outside}}.
 */
@Messages("socialismus.conditions")
public interface ConditionMessages {
	Denied denied();

	interface Denied {
		Permission permission();

		World world();

		Server server();

		Chat chat();

		Nearby nearby();

		Same same();

		Sees sees();

		Language language();

		Cooldown cooldown();
	}

	interface Permission {
		@Default("{@socialismus.messages.prefix}You <bad>need</bad> the permission <name>{permissions}</name> for this.")
		Message missing(String permissions);

		@Default("{@socialismus.messages.prefix}This is <bad>not for players</bad> with <name>{permissions}</name>.")
		Message held(String permissions);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> in <name>{worlds}</name>.")
		Message outside(String worlds);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> in <name>{world}</name>.")
		Message inside(String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> on <name>{servers}</name>.")
		Message outside(String servers);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> on <name>{server}</name>.")
		Message inside(String server);
	}

	interface Chat {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> in <name>{chats}</name> chat.")
		Message outside(String chats);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> in <name>{chat}</name> chat.")
		Message inside(String chat);
	}

	interface Nearby {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> within <number>{blocks}</number> blocks.")
		Message outside(String blocks);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> within <number>{blocks}</number> blocks.")
		Message inside(String blocks);
	}

	interface Same {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> in the same <name>{place}</name>.")
		Message outside(String place);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> in the same <name>{place}</name>.")
		Message inside(String place);
	}

	interface Sees {
		@Default("{@socialismus.messages.prefix}This player <bad>cannot see</bad> you.")
		Message hidden();
	}

	interface Language {
		@Default("{@socialismus.messages.prefix}This <bad>only works</bad> for <name>{languages}</name>.")
		Message outside(String languages);

		@Default("{@socialismus.messages.prefix}This does <bad>not work</bad> for <name>{language}</name>.")
		Message inside(String language);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}Wait <number>{remaining}</number> before you do that again.")
		Message waiting(String remaining);
	}
}
