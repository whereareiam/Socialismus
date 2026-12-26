package me.whereareiam.socialismus.module.swapper.common.config.dynamic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code catalogs/}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogsConfig {
	private List<Catalog> catalogs = new ArrayList<>();
}
