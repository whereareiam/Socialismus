package me.whereareiam.socialismus.module.warden.api.type;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * What happens to a text that breaks a rule, from the mildest to the strictest. When a text breaks several rules, the
 * strictest wins.
 */
public enum Outcome {
	/**
	 * It is sent as it is, for a rule that only tells the staff or runs commands.
	 */
	@JsonProperty("allow")
	ALLOW,

	/**
	 * It is sent with the parts that break the rule replaced.
	 */
	@JsonProperty("censor")
	CENSOR,

	/**
	 * Nobody gets it.
	 */
	@JsonProperty("refuse")
	REFUSE
}
