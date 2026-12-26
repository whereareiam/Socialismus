package me.whereareiam.socialismus.module.chatter.network;

import com.google.inject.Injector;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.answer.RemoteAnswers;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.network.api.NetworkResources;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Chatter on SocialismusNetwork: an answer everyone sees reaches the readers of its question on every node. Only
 * touched while SocialismusNetwork is installed, since its API is reachable only then.
 */
public final class ChatterNetwork {
	private final RemoteAnswers remote;
	private final NetworkAnswers answers;

	private ChatterNetwork(@NotNull Injector injector, @NotNull NetworkService network) {
		this.remote = injector.getInstance(RemoteAnswers.class);
		this.answers = new NetworkAnswers(
				network,
				injector.getInstance(ChatterRules.class),
				injector.getInstance(AnswerDelivery.class),
				injector.getInstance(ChatHistoryContainerService.class)
		);

		remote.use(answers);
	}

	/**
	 * Puts Chatter on the network SocialismusNetwork registered.
	 *
	 * @param resources Socialismus's resources, where SocialismusNetwork registered the network
	 * @param injector  Chatter's injector
	 * @return Chatter on the network, or empty when the network is not registered
	 */
	public static @NotNull Optional<ChatterNetwork> attach(@NotNull ResourceRegistry resources, @NotNull Injector injector) {
		return resources.get(NetworkResources.NETWORK).map(network -> new ChatterNetwork(injector, network));
	}

	/**
	 * Takes Chatter off the network: back to answering only the players this server hosts.
	 */
	public void detach() {
		remote.use(null);
		answers.close();
	}
}
