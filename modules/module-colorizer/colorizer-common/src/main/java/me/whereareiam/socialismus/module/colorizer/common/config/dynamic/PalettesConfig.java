package me.whereareiam.socialismus.module.colorizer.common.config.dynamic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code palettes/}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PalettesConfig {
	private List<Palette> palettes = new ArrayList<>();
}
