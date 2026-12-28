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
		@Default("{@socialismus.messages.prefix}<white>You need the permission <gray>{permissions}</gray> for this.</white>")
		Message missing(String permissions);

		@Default("{@socialismus.messages.prefix}<white>This is not for players with <gray>{permissions}</gray>.</white>")
		Message held(String permissions);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}<white>This only works in <gray>{worlds}</gray>.</white>")
		Message outside(String worlds);

		@Default("{@socialismus.messages.prefix}<white>This does not work in <gray>{world}</gray>.</white>")
		Message inside(String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}<white>This only works on <gray>{servers}</gray>.</white>")
		Message outside(String servers);

		@Default("{@socialismus.messages.prefix}<white>This does not work on <gray>{server}</gray>.</white>")
		Message inside(String server);
	}

	interface Chat {
		@Default("{@socialismus.messages.prefix}<white>This only works in <gray>{chats}</gray> chat.</white>")
		Message outside(String chats);

		@Default("{@socialismus.messages.prefix}<white>This does not work in <gray>{chat}</gray> chat.</white>")
		Message inside(String chat);
	}

	interface Nearby {
		@Default("{@socialismus.messages.prefix}<white>This only works within <gray>{blocks}</gray> blocks.</white>")
		Message outside(String blocks);

		@Default("{@socialismus.messages.prefix}<white>This does not work within <gray>{blocks}</gray> blocks.</white>")
		Message inside(String blocks);
	}

	interface Same {
		@Default("{@socialismus.messages.prefix}<white>This only works in the same <gray>{place}</gray>.</white>")
		Message outside(String place);

		@Default("{@socialismus.messages.prefix}<white>This does not work in the same <gray>{place}</gray>.</white>")
		Message inside(String place);
	}

	interface Sees {
		@Default("{@socialismus.messages.prefix}<white>This player cannot see you.</white>")
		Message hidden();
	}

	interface Language {
		@Default("{@socialismus.messages.prefix}<white>This only works for <gray>{languages}</gray>.</white>")
		Message outside(String languages);

		@Default("{@socialismus.messages.prefix}<white>This does not work for <gray>{language}</gray>.</white>")
		Message inside(String language);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}<white>Wait <gray>{remaining}</gray> before that again.</white>")
		Message waiting(String remaining);
	}
}
