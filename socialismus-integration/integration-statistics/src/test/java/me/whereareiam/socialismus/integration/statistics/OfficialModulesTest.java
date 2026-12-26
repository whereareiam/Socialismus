package me.whereareiam.socialismus.integration.statistics;

import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.model.ExtensionDescriptor;
import me.whereareiam.chassis.model.InstalledExtension;
import me.whereareiam.chassis.type.ExtensionState;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OfficialModulesTest {
	private static final String PACKAGE = "me.whereareiam.socialismus.module.";

	private final Extensions extensions = mock(Extensions.class);
	private final OfficialModules modules = new OfficialModules(() -> extensions, id -> Optional.of(OfficialModulesTest.class));

	@Test
	void knowsEveryModuleOfThisRepository() throws IOException {
		try (Stream<Path> files = Files.walk(Path.of("../../modules"))) {
			Set<String> ids = files
					.filter(file -> file.endsWith(Path.of("src/main/resources/module.yml")))
					.map(OfficialModulesTest::id)
					.collect(Collectors.toSet());

			assertEquals(ids, OfficialModules.IDS);
		}
	}

	@Test
	void namesOnlySocialismussModules() {
		install(
				module("chirper", "Chirper", PACKAGE + "chirper.Chirper", ExtensionState.ENABLED),
				module("secret", "Secret", "com.example.Secret", ExtensionState.ENABLED),
				module("other", "Other", "com.example.Other", ExtensionState.ENABLED)
		);

		assertEquals(List.of("Chirper", "custom"), modules.names());
	}

	@Test
	void doesNotTakeAnotherModuleForItsOwnByItsIdAlone() {
		install(module("chirper", "Chirper", "com.example.Chirper", ExtensionState.ENABLED));

		assertEquals(List.of("custom"), modules.names());
		assertEquals(List.of(), modules.classLoaders());
	}

	@Test
	void leavesOutModulesThatDoNotRun() {
		install(module("chirper", "Chirper", PACKAGE + "chirper.Chirper", ExtensionState.FAILED));

		assertEquals(List.of(), modules.names());
		assertEquals(List.of(), modules.classLoaders());
	}

	@Test
	void ownsTheErrorsOfItsRunningModules() {
		install(module("chirper", "Chirper", PACKAGE + "chirper.Chirper", ExtensionState.ENABLED));

		assertEquals(List.of(OfficialModulesTest.class.getClassLoader()), modules.classLoaders());
	}

	private void install(InstalledExtension... installed) {
		when(extensions.list()).thenReturn(List.of(installed));
	}

	private static InstalledExtension module(String id, String name, String main, ExtensionState state) {
		ExtensionDescriptor descriptor = mock(ExtensionDescriptor.class);
		when(descriptor.getId()).thenReturn(id);
		when(descriptor.getName()).thenReturn(name);
		when(descriptor.getMain()).thenReturn(main);

		return InstalledExtension.builder().id(id).descriptor(descriptor).jar(Path.of(id + ".jar")).state(state).build();
	}

	private static String id(Path descriptor) {
		try (Stream<String> lines = Files.lines(descriptor)) {
			return lines.filter(line -> line.startsWith("id: ")).findFirst().orElseThrow().substring(4).trim();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
