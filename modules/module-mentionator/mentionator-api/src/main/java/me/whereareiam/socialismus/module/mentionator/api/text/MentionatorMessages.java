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
	Help help();

	Mentions mentions();

	Limits limits();

	Denied denied();

	@Default("{@socialismus.messages.prefix}You <bad>may not tag</bad> everyone, only staff may.")
	Message everyoneDenied();

	@Default("{@socialismus.messages.prefix}Everyone was tagged a moment ago; wait <number>{remaining}</number>.")
	Message everyoneCooldown(String remaining);

	/**
	 * {@code /socialismus mentions}.
	 */
	interface Mentions {
		@Default("{@socialismus.messages.prefix}You hear <name>{mode}</name>. Tags you may use: {tags}")
		Message overview(Value mode, Value tags);

		@Default("{tag} <soft>({written})</soft>")
		Message tag(String tag, String written);

		@Default("<soft>, </soft>")
		Message separator();

		@Default("<soft>none</soft>")
		Message noTags();

		@Default("{@socialismus.messages.prefix}You hear <name>{mode}</name> now.")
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
		@Default("{@socialismus.messages.prefix}Only the first <number>{limit}</number> tags of a message <warn>count</warn>.")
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
		@Default("{@socialismus.messages.prefix}You <bad>may not use</bad> the tag <name>@{tag}</name>.")
		Message missing(String tag);
	}

	interface World {
		@Default("{@socialismus.messages.prefix}The tag <name>@{tag}</name> works <bad>only</bad> in <name>{worlds}</name>.")
		Message outside(String tag, String worlds);

		@Default("{@socialismus.messages.prefix}The tag <name>@{tag}</name> does <bad>not work</bad> in <name>{world}</name>.")
		Message inside(String tag, String world);
	}

	interface Server {
		@Default("{@socialismus.messages.prefix}The tag <name>@{tag}</name> works <bad>only</bad> on <name>{servers}</name>.")
		Message outside(String tag, String servers);

		@Default("{@socialismus.messages.prefix}The tag <name>@{tag}</name> does <bad>not work</bad> on <name>{server}</name>.")
		Message inside(String tag, String server);
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}Wait <number>{remaining}</number> before you use <name>@{tag}</name> again.")
		Message waiting(String tag, String remaining);
	}

	/**
	 * What the help says of the commands and their arguments. The commands' definitions refer to these texts.
	 */
	interface Help {
		Descriptions descriptions();

		Arguments arguments();
	}

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("Choose which tags notify you, and see the tags you may use.")
		Message mentions();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Mode")
		Message mode();
	}
}
