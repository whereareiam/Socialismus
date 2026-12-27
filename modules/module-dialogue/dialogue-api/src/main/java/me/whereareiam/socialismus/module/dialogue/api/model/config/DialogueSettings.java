package me.whereareiam.socialismus.module.dialogue.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.socialismus.service.spy.SpySettings;

import java.time.Duration;
import java.util.List;

/**
 * How Dialogue behaves, {@code settings} in its working directory, grouped by area.
 */
@Getter
@Setter
@ToString
public class DialogueSettings {
	/**
	 * Who may message whom, and how replies and conversations work.
	 */
	private Messaging messaging;

	/**
	 * What players decide about their own private messages.
	 */
	private Control control;

	/**
	 * Whether and which staff may read private messages between others, as each one is shown to its recipient.
	 */
	private SpySettings spy;

	/**
	 * Who may message whom, and how replies and conversations work.
	 */
	@Getter
	@Setter
	@ToString
	public static class Messaging {
		/**
		 * The styles of {@code styles.yml} whose tags a sender may use in private messages, by id, from lowest to
		 * highest: the sender gets the last one whose requirements they meet, checked on the sender's server.
		 * Without one, what a sender writes stays plain text.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private List<String> styles = List.of();

		/**
		 * Which conversation {@code /reply} answers.
		 */
		private Reply reply;

		/**
		 * How long conversations are kept, and how many.
		 */
		private Conversations conversations;

		/**
		 * What becomes of a message to a player who is away.
		 */
		private Offline offline;

		/**
		 * Whether {@code /message <player>} without a message makes the sender's chat go to that player until they
		 * leave with the same command.
		 */
		private boolean conversationMode;

		/**
		 * With SocialismusNetwork, how long to wait for the node a recipient is on to confirm a private message before
		 * the recipient counts as away.
		 */
		private Duration confirmation;

		/**
		 * What the sender must meet to send a private message, checked with the part sender on the sender's server.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements requires = Requirements.none();

		/**
		 * What the recipient must meet to receive a private message, checked with the parts recipient and sender. A
		 * recipient on another server, whom this server cannot check, meets only an empty list.
		 */
		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements reaches = Requirements.none();

		/**
		 * Which conversation {@code /reply} answers.
		 */
		@Getter
		@Setter
		@ToString
		public static class Reply {
			/**
			 * How long after its latest message a conversation can still be answered.
			 */
			private Duration timeout;
		}

		/**
		 * How long conversations are kept, and how many.
		 */
		@Getter
		@Setter
		@ToString
		public static class Conversations {
			/**
			 * How long a conversation is kept after its latest message.
			 */
			private Duration ttl;

			/**
			 * How many conversations a player keeps; the least recently active go first.
			 */
			private int maxConversations;
		}

		/**
		 * What becomes of a message to a player who is away.
		 */
		@Getter
		@Setter
		@ToString
		public static class Offline {
			/**
			 * Whether messages to players who joined before wait until they return. When off, the sender is told the
			 * recipient is not online.
			 */
			private boolean enabled;

			/**
			 * How many messages may wait for one player; further ones are refused.
			 */
			private int maxMessages;

			/**
			 * How many of them may be from the same sender.
			 */
			private int maxPerSender;

			/**
			 * How long a message waits before it is dropped.
			 */
			private Duration maxAge;

			/**
			 * How long after joining a player is shown who wrote to them.
			 */
			private Duration summaryDelay;
		}
	}

	/**
	 * What players decide about their own private messages.
	 */
	@Getter
	@Setter
	@ToString
	public static class Control {
		private Toggle toggle;

		private Ignore ignore;

		/**
		 * Turning private messages off.
		 */
		@Getter
		@Setter
		@ToString
		public static class Toggle {
			/**
			 * Whether players may turn private messages off.
			 */
			private boolean enabled;

			/**
			 * The senders whose messages still reach players who turned them off, checked with the part sender; an
			 * empty list lets everyone's through.
			 */
			@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
			private Requirements bypass = Requirements.none();
		}

		/**
		 * Ignoring players.
		 */
		@Getter
		@Setter
		@ToString
		public static class Ignore {
			/**
			 * Whether players may ignore others.
			 */
			private boolean enabled;

			/**
			 * Whether an ignored player's public chat is hidden as well as their private messages.
			 */
			private boolean includesChat;

			/**
			 * The players who cannot be ignored, such as staff, checked with the part sender; an empty list exempts
			 * everyone.
			 */
			@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
			private Requirements exempt = Requirements.none();
		}
	}
}
