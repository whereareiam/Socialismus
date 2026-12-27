package me.whereareiam.socialismus.module.roomster.common.config.defaults;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.chat.SpiedRooms;
import me.whereareiam.socialismus.service.spy.SpySettings;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Everyone makes private rooms, and staff public ones too.
 */
public class RoomsterSettingsDefaults implements DefaultsProvider<RoomsterSettings> {
	@Override
	public RoomsterSettings supply(RoomsterSettings settings) {
		settings.getCreation().setPublicRooms(ConditionLists.permission("socialismus.roomster.create.public"));
		settings.setLimits(new ArrayList<>(List.of(new RoomsterSettings.Limit(3, 10, 50, Requirements.none()))));
		settings.getNames().setMinimum(3);
		settings.getNames().setMaximum(24);
		settings.getInvites().setExpiry(Duration.ofMinutes(5));

		RoomsterSettings.Sound sound = settings.getSound();
		sound.setEnabled(true);
		sound.setKey("minecraft:entity.experience_orb.pickup");
		sound.setVolume(0.4f);
		sound.setPitch(1.6f);

		settings.getUnused().setDelete(false);
		settings.getUnused().setAfter(Duration.ofDays(30));
		settings.setSpy(SpySettings.defaults(SpiedRooms.ID, true, SpySettings.Repeat.ALWAYS));
		settings.setManage(ConditionLists.permission("socialismus.roomster.manage"));

		return settings;
	}

	/**
	 * The same where Dialogue is installed: players who ignore someone get no invites of them.
	 */
	public static class WithDialogue implements DefaultsProvider<RoomsterSettings> {
		@Override
		public RoomsterSettings supply(RoomsterSettings settings) {
			RoomsterSettings supplied = new RoomsterSettingsDefaults().supply(settings);
			supplied.getInvites().setReaches(ConditionLines.of(
					ConditionLines.not(ConditionLines.line("dialogue:ignores", "recipient", "sender"))
			));

			return supplied;
		}
	}
}
