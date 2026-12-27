package me.whereareiam.socialismus.module.chatter.api;

import me.whereareiam.socialismus.model.resource.ResourceKey;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;

/**
 * The resources Chatter registers for other modules.
 *
 * <pre>{@code
 * resources.get(ChatterResources.SOURCES).ifPresent(sources -> sources.register("mymodule:faq", source));
 * }</pre>
 */
public final class ChatterResources {
	/**
	 * Where the answers of rules with a {@code source} come from.
	 */
	public static final ResourceKey<AnswerSources> SOURCES =
			ResourceKey.create("chatter", "sources", AnswerSources.class);

	/**
	 * The files of {@code answers/}, for the answers a module brings with its source.
	 */
	public static final ResourceKey<AnswerFiles> ANSWERS =
			ResourceKey.create("chatter", "answers", AnswerFiles.class);

	private ChatterResources() {
	}
}
