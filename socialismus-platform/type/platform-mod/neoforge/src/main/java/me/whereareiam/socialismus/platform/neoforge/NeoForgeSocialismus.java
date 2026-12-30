package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Injector;
import me.whereareiam.attache.platform.standalone.StandaloneLibraryManager;
import me.whereareiam.attache.type.VerbosityMode;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.common.Socialismus;
import me.whereareiam.socialismus.common.chat.broadcast.ChatBroadcaster;
import me.whereareiam.socialismus.platform.common.PlatformInjector;
import me.whereareiam.socialismus.platform.neoforge.logging.NeoForgeLibraryLog;
import me.whereareiam.socialismus.platform.neoforge.message.ConnectionMessages;
import me.whereareiam.socialismus.platform.neoforge.message.NeoForgeChatDelivery;
import me.whereareiam.socialismus.platform.neoforge.message.NeoForgeMessageRetractor;
import me.whereareiam.socialismus.platform.neoforge.message.RetractChatPayload;
import me.whereareiam.socialismus.platform.neoforge.message.TaggedChatPayload;
import me.whereareiam.socialismus.platform.neoforge.permission.NeoForgePermissions;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.type.PluginType;
import me.whereareiam.socialismus.type.Version;
import me.whereareiam.statistica.platform.neoforge.NeoForgeStatistica;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

/**
 * Socialismus on a dedicated NeoForge server. It starts while the server sets its mods up, before the game asks for
 * commands and gathers permissions, so both know what Socialismus's files and modules name; its files are in
 * {@code config/socialismus}.
 */
@Mod(value = "socialismus", dist = Dist.DEDICATED_SERVER)
public final class NeoForgeSocialismus {
	private final Logger logger = LoggerFactory.getLogger(Constants.NAME);
	private final ModContainer container;
	private Injector injector;

	public NeoForgeSocialismus(@NotNull IEventBus modBus, @NotNull ModContainer container) {
		this.container = container;

		modBus.addListener(FMLDedicatedServerSetupEvent.class, event -> event.enqueueWork(this::start));
		modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerPayloads);
		NeoForge.EVENT_BUS.addListener(PermissionGatherEvent.Nodes.class, this::gatherPermissions);
		NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> stop());
	}

	private void start() {
		PluginType.setPluginType(PluginType.NEOFORGE);
		String minecraft = ModList.get().getModContainerById("minecraft").orElseThrow().getModInfo().getVersion().toString();
		Constants.SERVER_VERSION = Version.of(minecraft);
		Constants.PLATFORM_VERSION = minecraft;

		Path dataPath = FMLPaths.CONFIGDIR.get().resolve("socialismus");
		// Socialismus's own libraries came from Attache's locator with the other mods', and a module's go to the module's
		// class loader; NeoForge's takes none once the mods are found, so what is loaded here would have its own below it.
		ClassLoader below = new URLClassLoader("socialismus-libraries", new URL[0], getClass().getClassLoader());
		StandaloneLibraryManager libraries = new StandaloneLibraryManager(new NeoForgeLibraryLog(logger), dataPath, ".libraries", below);
		libraries.setVerbosityMode(VerbosityMode.SUMMARY);
		libraries.addMavenCentral();
		libraries.addRepository("https://registry.whereareiam.me/maven/packages");

		injector = PlatformInjector.create(dataPath, libraries, new NeoForgeInjectorConfiguration(logger, () -> NeoForgeStatistica.builder(this, container)));
		injector.getInstance(Socialismus.class).start();
		injector.getInstance(ChatBroadcaster.class).setDelivery(new NeoForgeChatDelivery());
		injector.getInstance(ChatHistoryService.class).setRetractor(new NeoForgeMessageRetractor());
		injector.getInstance(ConnectionMessages.class).start();
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event) {
		// Optional so vanilla clients and clients without the companion mod can still join.
		event.registrar("1").optional()
				.playToClient(TaggedChatPayload.TYPE, TaggedChatPayload.CODEC, (payload, context) -> {
				})
				.playToClient(RetractChatPayload.TYPE, RetractChatPayload.CODEC, (payload, context) -> {
				});
	}

	private void gatherPermissions(PermissionGatherEvent.Nodes event) {
		if (injector != null) injector.getInstance(NeoForgePermissions.class).register(event);
	}

	private void stop() {
		if (injector == null) return;

		injector.getInstance(ConnectionMessages.class).stop();
		injector.getInstance(Socialismus.class).stop();
	}
}
