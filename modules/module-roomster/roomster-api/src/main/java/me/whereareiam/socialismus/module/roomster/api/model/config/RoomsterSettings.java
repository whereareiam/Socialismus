package me.whereareiam.socialismus.module.roomster.api.model.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.socialismus.service.spy.SpySettings;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Roomster's {@code settings}: who makes rooms, how many, and how players come in.
 */
@Getter
@Setter
@ToString
public class RoomsterSettings {
	/**
	 * Who may make rooms.
	 */
	private Creation creation = new Creation();
	/**
	 * How many rooms and members there may be: the last entry a player meets counts.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private List<Limit> limits = new ArrayList<>();
	/**
	 * What a room may be called.
	 */
	private Names names = new Names();
	/**
	 * How players are invited.
	 */
	private Invites invites = new Invites();
	/**
	 * What members hear when someone else writes in their room.
	 */
	private Sound sound = new Sound();
	/**
	 * What happens to rooms nobody writes in.
	 */
	private Unused unused = new Unused();
	/**
	 * Whether and which staff may read rooms they are not in.
	 */
	private SpySettings spy = new SpySettings();
	/**
	 * Who may do everything in every room without being its member, checked with the part sender.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements manage = Requirements.none();

	/**
	 * Who may make rooms, checked with the part sender.
	 */
	@Getter
	@Setter
	@ToString
	public static class Creation {
		/**
		 * What a player must meet to make a private room.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements privateRooms = Requirements.none();
		/**
		 * What a player must meet to make a public room, or to make a room public.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements publicRooms = Requirements.none();
	}

	/**
	 * Limits for the players who meet its list; {@code -1} is no limit.
	 */
	@Getter
	@ToString
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Limit {
		/**
		 * How many rooms a player may own.
		 */
		private int owned;
		/**
		 * How many rooms a player may be in, their own included.
		 */
		private int joined;
		/**
		 * How many members a room of the player may have, the player included.
		 */
		private int members;
		/**
		 * What the player must meet for these limits, checked with the part sender.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements requires = Requirements.none();
	}

	/**
	 * What a room may be called: letters, digits and hyphens.
	 */
	@Getter
	@Setter
	@ToString
	public static class Names {
		/**
		 * The fewest characters.
		 */
		private int minimum;
		/**
		 * The most characters.
		 */
		private int maximum;
	}

	/**
	 * How players are invited.
	 */
	@Getter
	@Setter
	@ToString
	public static class Invites {
		/**
		 * How long an invite holds. The player cannot be invited to the same room again before.
		 */
		private Duration expiry;
		/**
		 * What an invited player must meet, checked with the parts recipient and sender, who invites.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements reaches = Requirements.none();
	}

	/**
	 * A sound.
	 */
	@Getter
	@Setter
	@ToString
	public static class Sound {
		/**
		 * Whether it is played.
		 */
		private boolean enabled;
		/**
		 * The sound's key, such as {@code minecraft:entity.experience_orb.pickup}.
		 */
		private String key;
		/**
		 * How loud.
		 */
		private float volume;
		/**
		 * How high.
		 */
		private float pitch;
	}

	/**
	 * What happens to rooms nobody writes in.
	 */
	@Getter
	@Setter
	@ToString
	public static class Unused {
		/**
		 * Whether they are deleted.
		 */
		private boolean delete;
		/**
		 * After how long without a message.
		 */
		private Duration after;
	}
}
