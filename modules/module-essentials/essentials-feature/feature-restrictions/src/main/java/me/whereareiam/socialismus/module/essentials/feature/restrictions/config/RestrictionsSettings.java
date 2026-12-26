package me.whereareiam.socialismus.module.essentials.feature.restrictions.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code modules/essentials/features/restrictions}.
 */
@Getter
@Setter
@ToString
public class RestrictionsSettings {
	private boolean enabled;

	/**
	 * The rules, checked in order; the first one a player does not meet refuses their message.
	 */
	private List<Rule> rules = new ArrayList<>();

	/**
	 * What a player must meet to write in some places.
	 */
	@Getter
	@Setter
	@ToString
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Rule {
		/**
		 * Names every chat in {@link #chats}.
		 */
		public static final String EVERY_CHAT = "*";

		private String id;

		/**
		 * The ids of the chats the rule is for, or {@code "*"} for all.
		 */
		private List<String> chats = new ArrayList<>();

		/**
		 * Whether the rule is for private messages too, which Dialogue sends.
		 */
		private boolean privateMessages;

		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements requires = Requirements.none();

		/**
		 * Returns whether the rule is for a chat.
		 */
		public boolean covers(@NotNull String chat) {
			return chats != null && (chats.contains(EVERY_CHAT) || chats.contains(chat));
		}
	}
}
