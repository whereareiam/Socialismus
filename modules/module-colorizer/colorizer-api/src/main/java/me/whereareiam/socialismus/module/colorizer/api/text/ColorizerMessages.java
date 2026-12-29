package me.whereareiam.socialismus.module.colorizer.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Colorizer tells players, in {@code modules/colorizer/languages/<language>.yml}. Why a palette's conditions
 * refused a player is under {@code colorizer.denied.}, before Socialismus's {@code socialismus.conditions.denied.}.
 */
@Messages("colorizer")
public interface ColorizerMessages {
	Help help();

	Palettes palettes();

	Command command();

	Denied denied();

	/**
	 * The palettes {@code /color} shows.
	 */
	interface Palettes {
		@Default({
				" ",
				"<gold><bold> Socialismus</bold> <white>Message colors",
				" ",
				"  {tabs}",
				"  {palettes}",
				" ",
				"  <white>{player}: {sample}",
				"  {action}",
				" "
		})
		Message list(Value tabs, Value palettes, String player, Value sample, Value action);

		Tabs tabs();

		@Default("<gray>Click to see these")
		Message tabHint();

		@Default("<white>{palette}")
		Message palette(Value palette);

		@Default("<white>[{palette}]")
		Message previewed(Value palette);

		@Default("<gray>, ")
		Message separator();

		@Default("This is how your messages look")
		Message sample();

		@Default({"{palette}", "<gray>Click for a preview"})
		Message preview(Value palette);

		@Default("<green>[Equip]")
		Message equip();

		@Default("<gray>Click to write in this color")
		Message equipHint();

		@Default("<gray>You write in this color")
		Message equipped();

		@Default("{@socialismus.messages.prefix}<white>There are no colors to choose from.</white>")
		Message none();
	}

	/**
	 * The two kinds of palettes, each as it looks while it is shown and while the other one is.
	 */
	interface Tabs {
		@Default("<gray>[Colors]")
		Message colors();

		@Default("<yellow>[Colors]")
		Message colorsShown();

		@Default("<gray>[Gradients]")
		Message gradients();

		@Default("<yellow>[Gradients]")
		Message gradientsShown();
	}

	/**
	 * What the commands answer.
	 */
	interface Command {
		@Default("{@socialismus.messages.prefix}<white>You now write in {palette}.</white>")
		Message changed(Value palette);

		@Default("{@socialismus.messages.prefix}<white>You write without a color of your own again.</white>")
		Message cleared();

		@Default("{@socialismus.messages.prefix}{reason}")
		Message refused(Value reason);

		@Default("{@socialismus.messages.prefix}<white>There is no color called <gray>{palette}</gray>.</white>")
		Message unknown(String palette);

		@Default("{@socialismus.messages.prefix}<white>The player <gray>{player}</gray> is not online.</white>")
		Message playerNotFound(String player);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> now writes in {palette}.</white>")
		Message given(String player, Value palette);
	}

	/**
	 * Why a palette's conditions refused a player. {@code /color} shows it in place of its button, so it has no
	 * prefix.
	 */
	interface Denied {
		Permission permission();

		World world();

		Server server();
	}

	interface Permission {
		@Default("<white>You may not use this color.</white>")
		Message missing();
	}

	interface World {
		@Default("<white>This color only works in <gray>{worlds}</gray>.</white>")
		Message outside(String worlds);

		@Default("<white>This color does not work in <gray>{world}</gray>.</white>")
		Message inside(String world);
	}

	interface Server {
		@Default("<white>This color only works on <gray>{servers}</gray>.</white>")
		Message outside(String servers);

		@Default("<white>This color does not work on <gray>{server}</gray>.</white>")
		Message inside(String server);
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
		@Default("Choose the color your messages are written in.")
		Message color();

		@Default("See the colors or the gradients.")
		Message colorList();

		@Default("See how your messages look in a color.")
		Message colorPreview();

		@Default("Write without a color of your own again.")
		Message colorOff();

		@Default("Choose the color a player's messages are written in, whatever it requires.")
		Message colorSet();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Color")
		Message palette();

		@Default("Colors or gradients")
		Message kind();
	}
}
