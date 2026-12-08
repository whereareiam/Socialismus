package me.whereareiam.socialismus.module.chirper.common.config.defaults;

import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.keystone.type.part.ActionBar;
import me.whereareiam.keystone.type.part.BossBar;
import me.whereareiam.keystone.type.part.Chat;
import me.whereareiam.keystone.type.part.Sound;
import me.whereareiam.keystone.type.part.Title;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.common.config.dynamic.AnnouncementsConfig;
import net.kyori.adventure.key.Key;

import java.time.Duration;
import java.util.List;

/**
 * The example announcements of a new {@code announcements.yml}: one of each kind of part, the boss bars draining
 * while they are shown.
 */
public class AnnouncementsDefaults implements DefaultsProvider<AnnouncementsConfig> {
	@Override
	public AnnouncementsConfig supply(AnnouncementsConfig config) {
		config.getAnnouncements().addAll(List.of(
				announcement("example0", Display.of(Chat.of(Content.of(String.join("\n",
						"",
						"<gold><bold> Socialismus:</bold></gold>",
						"<white>  Thanks for installing my plugin!",
						"<white>  If you have any questions, feel free to ask!",
						"",
						"<gray>   Discord: https://discord.arcadeya.com",
						"",
						"<gray>  If you like the plugin, please leave a review on the plugin page, it will help me a lot!",
						""
				))))),
				announcement("bossBarExample0", Display.of(
						draining("<red><bold>Warning</bold>:</red> <white>Low on coffee! Productivity may be affected!",
								net.kyori.adventure.bossbar.BossBar.Color.RED, net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_20, 5)
				)),
				announcement("bossBarExample1", Display.of(
						draining("<blue><bold>Alert</bold>:</blue> <white>Dance break in <gray>3… 2… 1!",
								net.kyori.adventure.bossbar.BossBar.Color.BLUE, net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_20, 3),
						ActionBar.of(Content.of("<light_purple>Don't forget to take a break and stretch!"))
				)),
				announcement("bossBarExample2", Display.of(
						draining("<gray>Hmm... my If-loop is stuck! <red>Help!",
								net.kyori.adventure.bossbar.BossBar.Color.WHITE, net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS, 10)
				)),
				announcement("titleExample0", Display.of(
						title("<dark_gray>Plugin developer is out of coffee!")
				)),
				announcement("titleExample1", Display.of(
						title("<dark_gray>whereareiam is now a neko!"),
						Sound.of(Key.key("entity.player.levelup"))
				))
		));

		return config;
	}

	private static Announcement announcement(String id, Display display) {
		return Announcement.builder()
				.id(id)
				.enabled(true)
				.settings(Announcement.AnnouncementSettings.builder().delay(0).repeat(true).build())
				.display(display)
				.build();
	}

	private static BossBar draining(
			String text,
			net.kyori.adventure.bossbar.BossBar.Color color,
			net.kyori.adventure.bossbar.BossBar.Overlay overlay,
			int seconds
	) {
		return BossBar.builder()
				.text(Content.of(text))
				.color(color)
				.overlay(overlay)
				.progress(1F)
				.progressTo(0F)
				.duration(Duration.ofSeconds(seconds))
				.build();
	}

	private static Title title(String subtitle) {
		return Title.builder()
				.title(Content.of("<gold><bold>Breaking news</bold></gold>"))
				.subtitle(Content.of(subtitle))
				.fadeIn(Duration.ofMillis(200))
				.stay(Duration.ofMillis(600))
				.fadeOut(Duration.ofMillis(200))
				.build();
	}
}
