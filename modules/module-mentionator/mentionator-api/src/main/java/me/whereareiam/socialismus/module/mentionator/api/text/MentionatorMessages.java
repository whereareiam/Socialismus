package me.whereareiam.socialismus.module.mentionator.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Mentionator tells players, in {@code modules/mentionator/languages/<language>.yml}. Why a tag's
 * conditions refused a player is under {@code mentionator.denied.}, before Socialismus's {@code socialismus.conditions.denied.};
 * the tags of {@code tags/groups.yml} pull in more, such as {@code {@mentionator.everyone-denied}}.
 */
@Messages("mentionator")
public interface MentionatorMessages {
	Mentions mentions();

	Limits limits();

	Denied denied();

	@Default("{@socialismus.messages.prefix}<white>Only staff may tag everyone.</white>")
	Message everyoneDenied();

	@Default("{@socialismus.messages.prefix}<white>Everyone was tagged a moment ago; wait <gray>{remaining}</gray>.</white>")
	Message everyoneCooldown(String remaining);

	/**
	 * {@code /socialismus mentions}.
	 */
	interface Mentions {
		@Default("{@socialismus.messages.prefix}<white>You hear <gray>{mode}</gray>. Tags you may use: {tags}")
		Message overview(Value mode, Value tags);

		@Default("<hover:show_text:'<gray>Written {written}'><aqua>{tag}</aqua></hover>")
		Message tag(String tag, String written);

		@Default("<gray>, ")
		Message separator();

		@Default("<gray>none")
		Message noTags();

		@Default("{@socialismus.messages.prefix}<white>You hear <gray>{mode}</gray> now.")
		Message changed(Value mode);

		Modes modes();
	}

	/**
	 * The names of the modes a player hears tags in.
	 */
	interface Modes {
		@Default("every tag")
		Message all();

		@Default("only tags of your name")
		Message direct();

		@Default("no tags")
		Message none();
	}

	interface Limits {
		@Default("{@socialismus.messages.prefix}<white>Only the first <gray>{limit}</gray> tags of a message count.")
		Message perMessage(long limit);
	}

	/**
	 * Why a tag's conditions refused the player who wrote it.
	 */
	interface Denied {
		Permission permission();

		World world();

		Server server();

		Cooldown cooldown();
	}

	interface Permission {
		@Default("{@socialismus.messages.prefix}<white>You may not use <gray>@{tag}</gray>.</white>")
		Message missing(String tag);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}<white><gray>@{tag}</gray> only works in <gray>{worlds}</gray>.</white>")
		Message outside(String tag, String worlds);

		@Default("{@socialismus.messages.prefix}<white><gray>@{tag}</gray> does not work in <gray>{world}</gray>.</white>")
		Message inside(String tag, String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}<white><gray>@{tag}</gray> only works on <gray>{servers}</gray>.</white>")
		Message outside(String tag, String servers);

		@Default("{@socialismus.messages.prefix}<white><gray>@{tag}</gray> does not work on <gray>{server}</gray>.</white>")
		Message inside(String tag, String server);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}<white>Wait <gray>{remaining}</gray> before using <gray>@{tag}</gray> again.</white>")
		Message waiting(String tag, String remaining);
	}
}
