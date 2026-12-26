package me.whereareiam.socialismus.module.swapper.common;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.swapper.api.CatalogService;
import me.whereareiam.socialismus.module.swapper.api.SwapperService;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.api.text.GeneratedSwapperMessages;
import me.whereareiam.socialismus.module.swapper.api.text.SwapperMessages;
import me.whereareiam.socialismus.module.swapper.common.catalog.DefaultCatalogService;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperConditions;
import me.whereareiam.socialismus.module.swapper.common.config.provider.CatalogsProvider;
import me.whereareiam.socialismus.module.swapper.common.config.provider.SwappersProvider;

import java.nio.file.Path;
import java.util.List;

/**
 * Binds Swapper's documents and services.
 */
@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		bind(Path.class).annotatedWith(Names.named("workingPath")).toInstance(workingPath);
		bind(SwapperMessages.class).toInstance(new GeneratedSwapperMessages());

		bind(SwappersProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<Swapper>>() {}).toProvider(SwappersProvider.class);

		bind(CatalogsProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<Catalog>>() {}).toProvider(CatalogsProvider.class);

		bind(SwapperService.class).to(SwapperConditions.class);
		bind(CatalogService.class).to(DefaultCatalogService.class);
	}
}
