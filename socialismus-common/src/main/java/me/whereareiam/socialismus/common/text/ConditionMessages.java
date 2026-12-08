package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * Why a condition refused a player, by its reason, in {@code languages/<language>/conditions.yml}: the texts every
 * feature falls back to when its own prefix, such as {@code chat.denied.*}, has none. A {@code requires:} line pulls
 * one in as {@code {@conditions.denied.world.outside}}.
 */
@Messages("conditions")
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
		@Default("{@messages.prefix}<white>You need the permission <gray>{permissions}</gray> for this.</white>")
		Message missing(String permissions);

		@Default("{@messages.prefix}<white>This is not for players with <gray>{permissions}</gray>.</white>")
		Message held(String permissions);
	}

	interface World {
		@Default("{@messages.prefix}<white>This only works in <gray>{worlds}</gray>.</white>")
		Message outside(String worlds);

		@Default("{@messages.prefix}<white>This does not work in <gray>{world}</gray>.</white>")
		Message inside(String world);
	}

	interface Server {
		@Default("{@messages.prefix}<white>This only works on <gray>{servers}</gray>.</white>")
		Message outside(String servers);

		@Default("{@messages.prefix}<white>This does not work on <gray>{server}</gray>.</white>")
		Message inside(String server);
	}

	interface Chat {
		@Default("{@messages.prefix}<white>This only works in <gray>{chats}</gray> chat.</white>")
		Message outside(String chats);

		@Default("{@messages.prefix}<white>This does not work in <gray>{chat}</gray> chat.</white>")
		Message inside(String chat);
	}

	interface Nearby {
		@Default("{@messages.prefix}<white>This only works within <gray>{blocks}</gray> blocks.</white>")
		Message outside(String blocks);

		@Default("{@messages.prefix}<white>This does not work within <gray>{blocks}</gray> blocks.</white>")
		Message inside(String blocks);
	}

	interface Same {
		@Default("{@messages.prefix}<white>This only works in the same <gray>{place}</gray>.</white>")
		Message outside(String place);

		@Default("{@messages.prefix}<white>This does not work in the same <gray>{place}</gray>.</white>")
		Message inside(String place);
	}

	interface Sees {
		@Default("{@messages.prefix}<white>This player cannot see you.</white>")
		Message hidden();
	}

	interface Language {
		@Default("{@messages.prefix}<white>This only works for <gray>{languages}</gray>.</white>")
		Message outside(String languages);

		@Default("{@messages.prefix}<white>This does not work for <gray>{language}</gray>.</white>")
		Message inside(String language);
	}

	interface Cooldown {
		@Default("{@messages.prefix}<white>Wait <gray>{remaining}</gray> before that again.</white>")
		Message waiting(String remaining);
	}
}
