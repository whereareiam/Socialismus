package me.whereareiam.socialismus.module.chatter.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Duration;

/**
 * Chatter's {@code settings}.
 */
@Getter
@Setter
@ToString
public class ChatterSettings {
	/**
	 * How long after a question in chat its answer comes, so it reads as a reply.
	 */
	private Duration delay;
}
