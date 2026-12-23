package me.whereareiam.socialismus.testing.environment;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.junit.platform.commons.support.AnnotationSupport;
import org.junit.platform.commons.support.ReflectionSupport;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every journey belongs to exactly one suite, so that running every suite runs every journey once, and
 * {@code servers.json} names for each platform exactly the suites with a journey for it, so that the workflows leave
 * none out. {@code anvilTest} runs what no suite claims, which is only this check.
 */
class JourneySuitesTest {
	private static final String PACKAGE = "me.whereareiam.socialismus.testing";

	@Test
	void placesEveryJourneyInExactlyOneSuite() {
		Set<String> suites = suites();

		List<String> misplaced = journeys()
				.filter(journey -> suitesOf(journey, suites).size() != 1)
				.map(journey -> journey.getDeclaringClass().getName() + "#" + journey.getName() + " " + suitesOf(journey, suites))
				.toList();

		assertEquals(List.of(), misplaced, "journeys outside exactly one of the suites " + suites);
	}

	@Test
	void namesTheSuitesOfEachPlatform() {
		Map<Platform, Set<String>> named = new TreeMap<>();
		Map<Platform, Set<String>> written = new TreeMap<>();
		for (Platform platform : Platform.values()) {
			named.put(platform, new TreeSet<>(Servers.PINNED.of(platform).getSuites()));
			written.put(platform, journeys()
					.filter(journey -> PlatformCondition.runsOn(journey, platform)
							&& PlatformCondition.runsOn(journey.getDeclaringClass(), platform))
					.flatMap(journey -> suitesOf(journey, suites()).stream())
					.collect(Collectors.toCollection(TreeSet::new)));
		}

		assertEquals(written, named, "the suites servers.json names are not the ones with journeys");
	}

	@Test
	void checksOnlySuitesOfThePlatform() {
		for (Platform platform : Platform.values()) {
			Servers.Runs runs = Servers.PINNED.of(platform);
			assertTrue(runs.getSuites().containsAll(runs.getChecks()), platform + " checks suites it does not have: " + runs.getChecks());
		}
	}

	private static Set<String> suites() {
		return Arrays.stream(Platform.values())
				.flatMap(platform -> Servers.PINNED.of(platform).getSuites().stream())
				.collect(Collectors.toCollection(TreeSet::new));
	}

	private static Stream<Method> journeys() {
		return ReflectionSupport.findAllClassesInPackage(PACKAGE, type -> type != JourneySuitesTest.class, name -> true).stream()
				.flatMap(type -> Arrays.stream(type.getDeclaredMethods()))
				.filter(method -> AnnotationSupport.isAnnotated(method, Testable.class));
	}

	private static List<String> suitesOf(Method journey, Set<String> suites) {
		return Stream.concat(tags(journey.getDeclaringClass()), tags(journey))
				.filter(suites::contains)
				.distinct()
				.sorted()
				.toList();
	}

	private static Stream<String> tags(AnnotatedElement element) {
		return AnnotationSupport.findRepeatableAnnotations(element, Tag.class).stream().map(Tag::value);
	}
}
