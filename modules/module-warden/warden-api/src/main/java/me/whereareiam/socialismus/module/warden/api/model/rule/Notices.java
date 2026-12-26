package me.whereareiam.socialismus.module.warden.api.model.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.keystone.model.Display;

/**
 * Who is told what when a rule is broken.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notices {
	/**
	 * What the player who wrote the text is told; it knows {@code {player}} and {@code {rule}}. Left out, they are
	 * told of a refusal in Warden's own words and nothing otherwise; empty, they are told nothing.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Display sender;

	/**
	 * What the staff is told, or nothing when left out; it knows {@code {player}}, {@code {rules}}, {@code {place}}
	 * and {@code {message}}, which hides what was written in a confidential place.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Display staff;
}
