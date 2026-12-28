package me.whereareiam.socialismus.common;

import com.google.inject.*;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.feature.polymorphic.PolymorphicFeature;
import me.whereareiam.configura.feature.postprocess.PostProcessFeature;
import me.whereareiam.configura.type.Format;
import me.whereareiam.keystone.common.configura.KeystoneModule;
import me.whereareiam.socialismus.common.player.DefaultPlayerCommands;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.common.chat.ChatCoordinator;
import me.whereareiam.socialismus.common.chat.ChatHistoryController;
import me.whereareiam.socialismus.common.chat.ChatLifecycle;
import me.whereareiam.socialismus.common.chat.DefaultChatCommandService;
import me.whereareiam.socialismus.common.chat.DefaultChatFocus;
import me.whereareiam.socialismus.common.chat.DefaultChatOwnershipService;
import me.whereareiam.socialismus.common.chat.condition.ChatSettingsConditions;
import me.whereareiam.socialismus.common.chat.condition.ConditionLifecycle;
import me.whereareiam.socialismus.common.chat.condition.DefaultChatConditions;
import me.whereareiam.socialismus.common.chat.processor.ChatMessageProcessor;
import me.whereareiam.socialismus.common.chat.processor.FormattedChatMessageProcessor;
import me.whereareiam.socialismus.common.chat.render.ClearPlaceholderResolver;
import me.whereareiam.socialismus.common.chat.render.DefaultChatRenderService;
import me.whereareiam.socialismus.common.chat.toggle.DefaultChatToggleService;
import me.whereareiam.socialismus.common.completion.ChatCompletionLifecycle;
import me.whereareiam.socialismus.common.completion.DefaultChatCompletions;
import me.whereareiam.socialismus.common.condition.ConditionConfiguration;
import me.whereareiam.socialismus.common.config.ConfigurationLifecycle;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.config.SocialismusConfiguraModule;
import me.whereareiam.socialismus.common.config.migration.SocialismusConfigMigrations;
import me.whereareiam.socialismus.common.config.provider.CommandsProvider;
import me.whereareiam.socialismus.common.config.provider.SettingsProvider;
import me.whereareiam.socialismus.common.config.provider.StylesProvider;
import me.whereareiam.socialismus.common.config.provider.UpdaterProvider;
import me.whereareiam.socialismus.common.config.provider.chat.ChatSettingsProvider;
import me.whereareiam.socialismus.common.config.provider.chat.ChatsProvider;
import me.whereareiam.socialismus.common.config.resolver.FileSystemConfigurationTypeResolver;
import me.whereareiam.socialismus.common.container.ChatContainer;
import me.whereareiam.socialismus.common.container.ChatHistoryContainer;
import me.whereareiam.socialismus.common.event.EventController;
import me.whereareiam.socialismus.common.integration.IntegrationLifecycle;
import me.whereareiam.socialismus.common.logging.LoggingLifecycle;
import me.whereareiam.socialismus.common.player.DefaultPlayerRegistry;
import me.whereareiam.socialismus.common.provider.*;
import me.whereareiam.socialismus.common.spy.DefaultSpying;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.store.StoreTidying;
import me.whereareiam.socialismus.common.style.DefaultStyles;
import me.whereareiam.socialismus.common.style.StyleLifecycle;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.common.text.DefaultTextService;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.GeneratedSocialismusMessages;
import me.whereareiam.socialismus.common.text.GeneratedSpyMessages;
import me.whereareiam.socialismus.common.text.PartConditions;
import me.whereareiam.socialismus.common.text.SocialismusMessages;
import me.whereareiam.socialismus.common.text.SpyMessages;
import me.whereareiam.socialismus.common.text.TextLifecycle;
import me.whereareiam.socialismus.common.updater.UpdateScheduler;
import me.whereareiam.socialismus.common.updater.provider.GitHubProvider;
import me.whereareiam.socialismus.common.updater.provider.ModrinthProvider;
import me.whereareiam.socialismus.common.updater.provider.SpigotMCProvider;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.config.ConfigurationTypeResolver;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.model.config.Updater;
import me.whereareiam.socialismus.model.style.StylesConfig;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.PlayerCommands;
import me.whereareiam.socialismus.service.SerializationService;
import me.whereareiam.socialismus.service.UpdateProvider;
import me.whereareiam.socialismus.service.chat.ChatCommandService;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatHistoryConditions;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.ChatToggleConditions;
import me.whereareiam.socialismus.service.chat.ChatToggleService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.chat.render.ChatMessageTransformer;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.service.completion.ChatCompletions;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.style.Styles;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.type.ConfigurationType;
import me.whereareiam.socialismus.type.module.ProviderType;
import me.whereareiam.socialismus.util.EventUtil;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.strata.Strata;
import me.whereareiam.strata.adapter.configura.StrataFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@SuppressWarnings("unused")
public class CommonConfiguration extends AbstractModule {
	private final Path dataPath;

	public CommonConfiguration(Path dataPath) {
		this.dataPath = dataPath;
	}

	@Override
	protected void configure() {
		requestInjection(this);

		// Lifecycles, started phase by phase and within a phase in this order
		Multibinder<RuntimeLifecycle> lifecycles = Multibinder.newSetBinder(binder(), RuntimeLifecycle.class);
		lifecycles.addBinding().to(LoggingLifecycle.class);
		lifecycles.addBinding().to(EventController.class);
		lifecycles.addBinding().to(ConfigurationLifecycle.class);
		lifecycles.addBinding().to(TextLifecycle.class);
		lifecycles.addBinding().to(IntegrationLifecycle.class);
		lifecycles.addBinding().to(ChatLifecycle.class);
		lifecycles.addBinding().to(ConditionLifecycle.class);
		lifecycles.addBinding().to(StyleLifecycle.class);
		lifecycles.addBinding().to(ChatCompletionLifecycle.class);
		lifecycles.addBinding().to(StoreTidying.class);
		lifecycles.addBinding().to(ConnectionLifecycle.class);
		lifecycles.addBinding().to(UpdateScheduler.class);

		// Configuration
		bind(ConfigurationTypeResolver.class)
				.to(FileSystemConfigurationTypeResolver.class)
				.asEagerSingleton();

		// Configs
		bind(SettingsProvider.class);
		bind(Settings.class).toProvider(SettingsProvider.class);

		bind(UpdaterProvider.class);
		bind(Updater.class).toProvider(UpdaterProvider.class);

		bind(CommandsProvider.class).asEagerSingleton();
		bind(Commands.class).toProvider(CommandsProvider.class);

		bind(ChatsProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<Chat>>() {
		})
				.annotatedWith(Names.named("chats"))
				.toProvider(ChatsProvider.class);

		bind(ChatSettingsProvider.class).asEagerSingleton();
		bind(ChatSettings.class).toProvider(ChatSettingsProvider.class);

		bind(StylesProvider.class).asEagerSingleton();
		bind(StylesConfig.class).toProvider(StylesProvider.class);

		bind(ChatToggleService.class).to(DefaultChatToggleService.class);
		bind(ChatCommandService.class).to(DefaultChatCommandService.class);

		// Services
		bind(TextService.class).to(DefaultTextService.class);
		bind(SocialismusMessages.class).toInstance(new GeneratedSocialismusMessages());
		bind(ChatMessages.class).toInstance(new GeneratedChatMessages());
		bind(SpyMessages.class).toInstance(new GeneratedSpyMessages());
		bind(SerializationService.class).to(SerializationServiceAdapter.class);
		bind(Stores.class).to(DefaultStores.class);
		bind(ChatCompletions.class).to(DefaultChatCompletions.class);
		bind(EventManager.class).to(EventController.class);
		bind(PlayerRegistry.class).to(DefaultPlayerRegistry.class);
		bind(ChatCoordinationService.class).to(ChatCoordinator.class);
		bind(ChatContainerService.class).to(ChatContainer.class);
		bind(ChatHistoryContainerService.class).to(ChatHistoryContainer.class);
		bind(ChatHistoryService.class).to(ChatHistoryController.class);
		bind(ChatOwnershipService.class).to(DefaultChatOwnershipService.class);
		bind(ChatRenderService.class).to(DefaultChatRenderService.class);
		bind(ChatFocus.class).to(DefaultChatFocus.class);
		bind(Spying.class).to(DefaultSpying.class);

		// Updater
		bind(UpdateProvider.class).annotatedWith(Names.named(ProviderType.MODRINTH.toString()))
				.to(ModrinthProvider.class);
		bind(UpdateProvider.class).annotatedWith(Names.named(ProviderType.GITHUB.toString()))
				.to(GitHubProvider.class);
		bind(UpdateProvider.class).annotatedWith(Names.named(ProviderType.SPIGOT.toString()))
				.to(SpigotMCProvider.class);

		// Conditions
		install(new ConditionConfiguration());
		bind(ChatConditions.class).to(DefaultChatConditions.class);
		bind(ChatHistoryConditions.class).to(ChatSettingsConditions.class);
		bind(ChatToggleConditions.class).to(ChatSettingsConditions.class);
		bind(Styles.class).to(DefaultStyles.class);
		bind(Writings.class).to(DefaultWritings.class);
		bind(PlayerCommands.class).to(DefaultPlayerCommands.class);

		// Other
		bind(new TypeLiteral<WorkerProcessor<ChatMessage>>() {
		}).to(ChatMessageProcessor.class);
		bind(new TypeLiteral<WorkerProcessor<FormattedChatMessage>>() {
		}).to(FormattedChatMessageProcessor.class);

		bind(new TypeLiteral<Registry<ChatMessageTransformer>>() {
		}).to(ChatMessageTransformerProvider.class).asEagerSingleton();
		bind(new TypeLiteral<Set<ChatMessageTransformer>>() {
		}).toProvider(ChatMessageTransformerProvider.class).asEagerSingleton();

		bind(new TypeLiteral<Registry<ChatPlaceholderResolver>>() {
		}).to(ChatPlaceholderResolverProvider.class).asEagerSingleton();
		bind(new TypeLiteral<Set<ChatPlaceholderResolver>>() {
		}).toProvider(ChatPlaceholderResolverProvider.class).asEagerSingleton();

		bind(ClearPlaceholderResolver.class).asEagerSingleton();

		Multibinder.newSetBinder(binder(), Integration.class, Names.named("integrationCandidates"));

		bind(new TypeLiteral<Registry<Integration>>() {
		}).to(IntegrationProvider.class).asEagerSingleton();
		bind(new TypeLiteral<Set<Integration>>() {
		}).toProvider(IntegrationProvider.class).asEagerSingleton();

		bind(new TypeLiteral<Registry<Reloadable>>() {
		}).to(ReloadableProvider.class).asEagerSingleton();
		bind(new TypeLiteral<Set<Reloadable>>() {
		}).annotatedWith(Names.named("reloadables")).toProvider(ReloadableProvider.class);
	}

	@Inject
	void initializeEventUtil(EventManager eventManager) {
		EventUtil.initialize(eventManager);
	}

	@Provides
	@Singleton
	Strata provideStrata(Configura configura, @Named("dataPath") Path dataPath) {
		return new Strata(List.of(SocialismusConfigMigrations.on(configura, dataPath)));
	}

	@Provides
	@Singleton
	Path provideBasePath() {
		return ensureDirectory(dataPath, "data");
	}

	@Provides
	@Singleton
	@Named("dataPath")
	Path provideNamedDataPath() {
		return ensureDirectory(dataPath, "data");
	}

	@Provides
	@Singleton
	@Named("modulesPath")
	Path provideModulesPath() {
		return ensureDirectory(dataPath.resolve("modules"), "modules");
	}

	@Provides
	@Singleton
	@Named("chatPath")
	Path provideChatPath() {
		return ensureDirectory(dataPath.resolve("chat"), "chat");
	}

	@Provides
	@Singleton
	Configura provideConfigura(@Named("dataPath") Path dataPath, PartConditions parts) {
		ConfigurationType type = new FileSystemConfigurationTypeResolver(dataPath).getConfigurationType();
		Format format = type == ConfigurationType.JSON ? Format.JSON : Format.YAML;

		return Config.builder()
				.format(format)
				.module(new SocialismusConfiguraModule())
				.module(new KeystoneModule(parts))
				.feature(PostProcessFeature.defaults())
				.feature(PolymorphicFeature.defaults())
				.feature(new ConditiaFeature())
				.feature(new StrataFeature())
				.build();
	}

	private Path ensureDirectory(Path path, String label) {
		try {
			Files.createDirectories(path);
			return path;
		} catch (IOException e) {
			throw new RuntimeException("Failed to create " + label + " directory", e);
		}
	}
}
