package me.whereareiam.socialismus.module.swapper.common.config.dynamic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code swappers/}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SwappersConfig {
	private List<Swapper> swappers = new ArrayList<>();
}
