package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

import java.util.List;

/**
 * What a member of a room is, and so may do: an entry of {@code roles.yml} or a role another module adds through
 * {@link me.whereareiam.socialismus.module.roomster.api.RoomRoles}.
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class RoomRole {
	/**
	 * The id of the owner's role. Every room has exactly one owner, who has every right.
	 */
	public static final String OWNER = "owner";
	/**
	 * Stands for every right in a role's list.
	 */
	public static final String EVERY_RIGHT = "*";

	/**
	 * The role's id, such as {@code moderator}, or {@code <module id>:<name>} for a role of another module.
	 */
	private String id;
	/**
	 * What players read, such as {@code Moderator}.
	 */
	private String name;
	/**
	 * The ids of the rights its members have, or {@link #EVERY_RIGHT}.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private List<String> rights = List.of();
}
