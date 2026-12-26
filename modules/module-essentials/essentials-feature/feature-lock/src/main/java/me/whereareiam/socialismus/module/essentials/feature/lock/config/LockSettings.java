package me.whereareiam.socialismus.module.essentials.feature.lock.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

/**
 * {@code modules/essentials/features/lock}.
 */
@Getter
@Setter
@ToString
public class LockSettings {
	private boolean enabled;

	/**
	 * Who writes in a locked chat all the same; an empty list spares nobody.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements bypass = Requirements.none();
}
