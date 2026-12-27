package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.api.network.type.ForwardingMode;
import me.whereareiam.anvil.api.process.model.MinecraftProxy;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import me.whereareiam.anvil.api.workspace.model.AssetSource;
import me.whereareiam.anvil.api.workspace.model.WorkspaceAsset;
import me.whereareiam.anvil.api.workspace.model.WorkspacePlan;
import me.whereareiam.anvil.api.workspace.type.AssetInstallMode;
import me.whereareiam.anvil.integration.junit.AnvilScenarioFactory;
import me.whereareiam.anvil.integration.junit.ScenarioResources;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds the network a {@link Socialismus} declaration describes.
 */
public final class SocialismusScenarios implements AnvilScenarioFactory<Socialismus> {
	/**
	 * The settings of Proxy Compatible Forge, with the secret Anvil makes for each run.
	 */
	private static final String FORWARDING = """
			[forwarding]
			enabled = true
			mode = "MODERN"
			secret = "${anvil.forwarding.secret}"
			""";

	@Override
	public @NotNull AnvilScenario create(@NotNull Socialismus socialismus, @NotNull ScenarioResources resources) {
		return scenario(socialismus);
	}

	/**
	 * Builds the network a declaration describes, for a journey or a development scenario.
	 *
	 * @param socialismus the declaration
	 */
	@NotNull
	public static AnvilScenario scenario(@NotNull Socialismus socialismus) {
		Network network = socialismus.network();
		ServerFiles files = new ServerFiles();
		for (Class<? extends Consumer<ServerFiles>> change : socialismus.configure())
			instantiate(change).accept(files);

		AnvilScenario.AnvilScenarioBuilder scenario = AnvilScenario.builder().name(name(socialismus));
		if (!socialismus.downloads()) scenario.setupHook(anvil -> {
			for (String process : network.socialismus())
				LibraryFolder.requireNoDownload(anvil, process, network.libraryFolders(process));
		});
		for (Container container : socialismus.containers())
			scenario.container(container.process());

		for (String backend : network.backends()) {
			MinecraftServer.MinecraftServerBuilder server = network.server(backend);
			WorkspacePlan.WorkspacePlanBuilder workspace = WorkspacePlan.builder();
			if (network.proxied() && Platform.CURRENT == Platform.NEOFORGE) forward(network, backend, server, workspace);
			if (network.socialismus().contains(backend)) {
				install(workspace, network, backend, socialismus, files);
				statistics(workspace, network, backend, socialismus).forEach(server::jvmArgument);
			}
			scenario.server(server.workspace(workspace.build()).build());
		}
		if (!network.proxied() && socialismus.accounts())
			throw new IllegalArgumentException("Only a network with a proxy verifies accounts, not " + network);
		if (!network.proxied()) return scenario.entrypoint(network.entryServer()).build();

		MinecraftProxy.MinecraftProxyBuilder proxy = network.proxy();
		if (socialismus.accounts()) proxy.onlineMode(true).sessionServer(Accounts.sessionServer());
		for (String listener : socialismus.proxyListeners())
			proxy.listener(listener);
		if (network.socialismus().contains(Network.PROXY)) {
			ServerFiles proxyFiles = new ServerFiles();
			for (Class<? extends Consumer<ServerFiles>> change : socialismus.configure())
				instantiate(change).accept(proxyFiles);
			for (Class<? extends Consumer<ServerFiles>> change : socialismus.proxyConfigure())
				instantiate(change).accept(proxyFiles);
			WorkspacePlan.WorkspacePlanBuilder workspace = WorkspacePlan.builder();
			install(workspace, network, Network.PROXY, socialismus, proxyFiles);
			statistics(workspace, network, Network.PROXY, socialismus).forEach(proxy::jvmArgument);
			proxy.workspace(workspace.build());
		}

		return scenario.entrypoint(Network.PROXY).proxy(proxy.build()).build();
	}

	/**
	 * Lets a NeoForge backend take players from Velocity: NeoForge has no forwarding of its own, so the server runs
	 * Proxy Compatible Forge, as an admin's would.
	 */
	private static void forward(
			Network network,
			String backend,
			MinecraftServer.MinecraftServerBuilder server,
			WorkspacePlan.WorkspacePlanBuilder workspace
	) {
		server.forwarding(ForwardingMode.MODERN);
		workspace.asset(WorkspaceAsset.builder()
						.group("forwarding")
						.source(AssetSource.artifact("proxy-compatible-forge"))
						.target(Path.of(network.plugins(backend), "proxy-compatible-forge.jar"))
						.build())
				.asset(WorkspaceAsset.builder()
						.group("forwarding")
						.source(AssetSource.text(FORWARDING))
						.target(Path.of("config", "proxy-compatible-forge.toml"))
						.build());
	}

	/**
	 * Installs Socialismus with its modules, plugins and files in a process's workspace.
	 */
	private static void install(
			WorkspacePlan.WorkspacePlanBuilder workspace,
			Network network,
			String process,
			Socialismus socialismus,
			ServerFiles files
	) {
		String data = network.data(process);
		workspace.asset(WorkspaceAsset.builder()
						.group("socialismus")
						.source(AssetSource.artifact(network.artifact(process, socialismus.bundle())))
						.target(Path.of(network.plugins(process), "Socialismus.jar"))
						.build());
		if (!socialismus.downloads()) for (String folder : network.libraryFolders(process))
			LibraryFolder.fill(workspace, folder);

		// Attache's locator is a server's too; the proxy's jar loads its libraries by itself.
		if (Platform.CURRENT == Platform.NEOFORGE && !process.equals(Network.PROXY))
			workspace.asset(WorkspaceAsset.builder()
							.group("socialismus")
							.source(AssetSource.artifact("attache-neoforge"))
							.target(Path.of(network.plugins(process), "attache-neoforge.jar"))
							.build());

		// The plugins are a server's; a proxy runs none of them.
		if (!process.equals(Network.PROXY)) for (Plugin plugin : socialismus.plugins())
			workspace.asset(WorkspaceAsset.builder()
					.group("plugins")
					.source(AssetSource.artifact(plugin.artifact()))
					.target(Path.of(network.plugins(process), plugin.fileName() + ".jar"))
					.build());
		for (Module module : socialismus.modules())
			workspace.asset(moduleJar(data, module.artifact(), module.id()));
		for (ModuleFixture fixture : socialismus.moduleFixtures())
			workspace.asset(moduleJar(data, fixture.artifact(), fixture.id()));

		if (!socialismus.data().isBlank())
			seeds(socialismus.data()).forEach(file -> workspace.asset(WorkspaceAsset.builder()
					.group("socialismus-data")
					.source(AssetSource.path(file.source()))
					.target(Path.of(data).resolve(file.path()))
					.mode(AssetInstallMode.SEED_ONCE)
					.build()));

		files.files().forEach((path, content) -> workspace.asset(WorkspaceAsset.builder()
				.group("socialismus-configuration")
				.source(AssetSource.text(content))
				.target(Path.of(data, path))
				.build()));
	}

	/**
	 * Points FastStats at the journeys' stand-in, with the file an admin's server has since its second start, or turns
	 * it off.
	 *
	 * @return the options of the process's Java
	 */
	private static List<String> statistics(
			WorkspacePlan.WorkspacePlanBuilder workspace,
			Network network,
			String process,
			Socialismus socialismus
	) {
		if (!socialismus.statistics()) return List.of("-Dfaststats.enabled=false");

		workspace.asset(WorkspaceAsset.builder()
				.group("statistics")
				.source(AssetSource.text(StatisticsReceiver.config(name(socialismus))))
				.target(Path.of(network.data(process)).resolveSibling("faststats").resolve("config.properties"))
				.build());

		String address = StatisticsReceiver.address();
		return List.of("-Dfaststats.metrics-server=" + address, "-Dfaststats.error-tracker-server=" + address);
	}

	private static WorkspaceAsset moduleJar(String data, String artifact, String id) {
		return WorkspaceAsset.builder()
				.group("socialismus-modules")
				.source(AssetSource.artifact(artifact))
				.target(Path.of(data, "modules", id + ".jar"))
				.build();
	}

	private static List<Seed> seeds(String resource) {
		URL url = SocialismusScenarios.class.getClassLoader().getResource(resource);
		if (url == null) throw new IllegalArgumentException("The test resources have no directory " + resource);

		try {
			Path root = Path.of(url.toURI());
			try (Stream<Path> paths = Files.walk(root)) {
				return paths.filter(Files::isRegularFile)
						.map(path -> new Seed(path, root.relativize(path)))
						.toList();
			}
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not list " + resource, failure);
		} catch (URISyntaxException failure) {
			throw new IllegalArgumentException("Could not locate " + resource, failure);
		}
	}

	private static Consumer<ServerFiles> instantiate(Class<? extends Consumer<ServerFiles>> change) {
		try {
			var constructor = change.getDeclaredConstructor();
			constructor.setAccessible(true);
			return constructor.newInstance();
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException(change.getName() + " needs a constructor without parameters", failure);
		}
	}

	/**
	 * Names the network after everything that sets it apart, versions included, so different networks never share a
	 * workspace.
	 */
	private static String name(Socialismus socialismus) {
		Network network = socialismus.network();
		return Stream.of(
						"socialismus",
						network.name(),
						Platform.CURRENT.name(),
						socialismus.bundle() ? "bundle" : "",
						socialismus.data().replace('/', '-'),
						Arrays.stream(socialismus.plugins()).map(Plugin::name).collect(Collectors.joining("+")),
						Arrays.stream(socialismus.modules()).map(Module::name).collect(Collectors.joining("+")),
						Arrays.stream(socialismus.moduleFixtures()).map(ModuleFixture::name).collect(Collectors.joining("+")),
						Arrays.stream(socialismus.containers()).map(Container::name).collect(Collectors.joining("+")),
						String.join("+", socialismus.proxyListeners()),
						Arrays.stream(socialismus.configure()).map(SocialismusScenarios::changeName).collect(Collectors.joining("+")),
						Arrays.stream(socialismus.proxyConfigure()).map(SocialismusScenarios::changeName).collect(Collectors.joining("+")),
						Versions.MINECRAFT,
						network.proxied() ? "velocity" + Versions.VELOCITY : "",
						socialismus.statistics() ? "statistics" : "",
						socialismus.accounts() ? "accounts" : "",
						socialismus.downloads() ? "downloads" : "")
				.filter(part -> !part.isBlank())
				.collect(Collectors.joining("-"))
				.toLowerCase(Locale.ROOT);
	}

	/**
	 * Names a change by its class and the class it is declared in, since journeys of different classes give their
	 * changes the same simple name.
	 */
	private static String changeName(Class<?> change) {
		Class<?> owner = change.getEnclosingClass();
		return owner == null ? change.getSimpleName() : owner.getSimpleName() + "." + change.getSimpleName();
	}

	private record Seed(Path source, Path path) {
	}
}
