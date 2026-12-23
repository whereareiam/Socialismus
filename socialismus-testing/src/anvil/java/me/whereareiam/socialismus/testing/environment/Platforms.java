package me.whereareiam.socialismus.testing.environment;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Limits a journey to the platforms it applies to, such as Bubbler's to the ones PacketEvents runs on; a journey
 * without it runs on each. In a run of another platform it is skipped before its network starts.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(PlatformCondition.class)
public @interface Platforms {
	/**
	 * The platforms the journey runs on.
	 */
	@NotNull
	Platform[] value();
}
