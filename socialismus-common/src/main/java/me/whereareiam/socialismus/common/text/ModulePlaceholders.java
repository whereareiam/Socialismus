package me.whereareiam.socialismus.common.text;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.keystone.Placeholders;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.util.PlaceholderUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

/**
 * Fills the placeholders of the integrations modules registered in every text and format. Those Socialismus brings
 * itself, such as PlaceholderAPI's, are left to Keystone, which fills them already.
 */
@Singleton
public class ModulePlaceholders implements Placeholders.Text {
	private final Provider<Set<Integration>> registered;
	private final Provider<Set<Integration>> own;

	@Inject
	public ModulePlaceholders(
			@NotNull Provider<Set<Integration>> registered,
			@NotNull @Named("integrationCandidates") Provider<Set<Integration>> own
	) {
		this.registered = registered;
		this.own = own;
	}

	@Override
	public @NotNull String fill(@NotNull Recipient about, @NotNull String text) {
		if (text.indexOf('%') < 0) return text;

		return about.uniqueId()
				.flatMap(player -> PlaceholderUtil.resolve(modules(), player, text))
				.orElse(text);
	}

	private List<Integration> modules() {
		Set<Integration> known = own.get();

		return registered.get().stream().filter(integration -> !known.contains(integration)).toList();
	}
}
