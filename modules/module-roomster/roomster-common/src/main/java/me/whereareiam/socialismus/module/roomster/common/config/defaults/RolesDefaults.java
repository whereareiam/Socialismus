package me.whereareiam.socialismus.module.roomster.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * An owner, moderators and members.
 */
@Singleton
public class RolesDefaults implements DefaultsProvider<RolesConfig> {
	@Override
	public RolesConfig supply(RolesConfig config) {
		config.setRoles(new ArrayList<>(List.of(
				new RoomRole(RoomRole.OWNER, "Owner", List.of(RoomRole.EVERY_RIGHT)),
				new RoomRole("moderator", "Moderator", List.of(
						RoomRight.WRITE.getId(),
						RoomRight.INVITE.getId(),
						RoomRight.KICK.getId(),
						RoomRight.BAN.getId()
				)),
				new RoomRole("member", "Member", List.of(RoomRight.WRITE.getId()))
		)));

		return config;
	}
}
