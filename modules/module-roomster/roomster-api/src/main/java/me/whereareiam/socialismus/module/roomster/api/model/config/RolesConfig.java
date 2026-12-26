package me.whereareiam.socialismus.module.roomster.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;

import java.util.ArrayList;
import java.util.List;

/**
 * Roomster's {@code roles}: the roles of the rooms.
 */
@Getter
@Setter
@ToString
public class RolesConfig {
	/**
	 * The roles, the highest first. New members get the last one.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private List<RoomRole> roles = new ArrayList<>();
}
