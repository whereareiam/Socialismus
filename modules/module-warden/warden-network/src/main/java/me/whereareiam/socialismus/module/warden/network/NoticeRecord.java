package me.whereareiam.socialismus.module.warden.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * What travels on {@code warden:notices}: a broken rule the staff of every node is told of. Each node words it with
 * its own rule, in the languages of its players.
 */
@Getter
@Setter
@ToString(exclude = "message")
@NoArgsConstructor
@AllArgsConstructor
public class NoticeRecord {
	/**
	 * The name of the player who broke the rules.
	 */
	private String player;

	/**
	 * The ids of the rules.
	 */
	private List<String> rules;

	/**
	 * Where they wrote it.
	 */
	private String place;

	/**
	 * What they wrote; {@code null} when it is confidential.
	 */
	private String message;

	/**
	 * The id of the rule whose words the notice takes.
	 */
	private String wordedBy;

	/**
	 * The step of that rule's escalation.
	 */
	private int step;
}
