package me.whereareiam.socialismus.module.warden.api.model.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.module.warden.api.type.Outcome;

import java.util.List;

/**
 * What follows when a text breaks a rule.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reaction {
	/**
	 * What happens to the text.
	 */
	@Builder.Default
	private Outcome outcome = Outcome.REFUSE;

	/**
	 * Who is told what; the staff nothing and the writer of a refusal alone when left out.
	 */
	private Notices notify;

	/**
	 * Commands the console runs on the server the text was written on; they know {@code {player}} and {@code {rule}},
	 * never the text. None when left out.
	 */
	private List<String> commands;
}
