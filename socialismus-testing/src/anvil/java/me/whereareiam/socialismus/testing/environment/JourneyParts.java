package me.whereareiam.socialismus.testing.environment;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Tag;
import org.junit.platform.commons.annotation.Testable;
import org.junit.platform.commons.support.AnnotationSupport;
import org.junit.platform.commons.support.ReflectionSupport;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Deals the journeys to the parts of a run, so that several machines share one suite: a part takes the journeys dealt to
 * it and skips the others. {@code -Psocialismus.journeys.part=1} and {@code -Psocialismus.journeys.parts=2} run the first
 * of two. Nobody lists what a part holds, so a new journey joins one by itself.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class JourneyParts {
	/** The part of this run, from 1. */
	static final int PART = Integer.getInteger("socialismus.journeys.part", 1);
	/** How many parts share the journeys of this run. */
	static final int PARTS = Integer.getInteger("socialismus.journeys.parts", 1);

	private static final String PACKAGE = "me.whereareiam.socialismus.testing";
	private static final String SPLIT_SUITE = "compatibility";

	/**
	 * Returns every journey there is, on whichever platform and version it runs.
	 */
	@NotNull
	static Stream<Method> journeys() {
		return ReflectionSupport.findAllClassesInPackage(PACKAGE, type -> type != JourneySuitesTest.class, name -> true).stream()
				.flatMap(type -> Arrays.stream(type.getDeclaredMethods()))
				.filter(method -> AnnotationSupport.isAnnotated(method, Testable.class));
	}

	/**
	 * Returns the tags of a journey, its class's included.
	 */
	@NotNull
	static Stream<String> tags(@NotNull Method journey) {
		return Stream.<AnnotatedElement>of(journey.getDeclaringClass(), journey)
				.flatMap(element -> AnnotationSupport.findRepeatableAnnotations(element, Tag.class).stream())
				.map(Tag::value);
	}

	/**
	 * Deals the journeys that run on a platform, at the Minecraft version of this run, to parts that start about as many
	 * servers each. The journeys of the split suite are dealt before the others, so its parts are even whatever else there
	 * is. Every machine deals alike, since only the journeys themselves decide.
	 *
	 * @param platform the platform
	 * @param parts    how many parts there are
	 * @return the part of each journey, from 1
	 */
	@NotNull
	static Map<Method, Integer> deal(@NotNull Platform platform, int parts) {
		List<Method> journeys = journeys()
				.filter(journey -> applies(journey, platform) && applies(journey.getDeclaringClass(), platform))
				.sorted(Comparator.comparing((Method journey) -> tags(journey).noneMatch(SPLIT_SUITE::equals))
						.thenComparing(JourneyParts::servers, Comparator.reverseOrder())
						.thenComparing(Method::toString))
				.toList();

		int[] servers = new int[parts];
		Map<Method, Integer> dealt = new HashMap<>();
		for (Method journey : journeys) {
			int lightest = lightest(servers);
			servers[lightest] += servers(journey);
			dealt.put(journey, lightest + 1);
		}

		return dealt;
	}

	/**
	 * Returns how many servers a journey's network starts, which decide how long it takes.
	 */
	static int servers(@NotNull Method journey) {
		return AnnotationSupport.findAnnotation(journey, Socialismus.class)
				.or(() -> AnnotationSupport.findAnnotation(journey.getDeclaringClass(), Socialismus.class))
				.map(socialismus -> socialismus.network().backends().size())
				.orElse(1);
	}

	private static boolean applies(AnnotatedElement element, Platform platform) {
		return PlatformCondition.runsOn(element, platform) && MinecraftVersionCondition.runsAtThisVersion(element);
	}

	private static int lightest(int[] servers) {
		int lightest = 0;
		for (int part = 1; part < servers.length; part++)
			if (servers[part] < servers[lightest]) lightest = part;

		return lightest;
	}
}
