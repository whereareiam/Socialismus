package me.whereareiam.socialismus.module.warden.api.model.offence;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * How often and when a player broke rules, never what they wrote.
 */
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Offences {
	/**
	 * The player's name when they last broke a rule.
	 */
	private String player;

	/**
	 * When they broke each rule, the oldest first, by the rule's id.
	 */
	private Map<String, List<Instant>> rules = new TreeMap<>();
}
