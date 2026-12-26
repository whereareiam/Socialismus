package me.whereareiam.socialismus.module.warden.network;

import com.google.inject.Injector;
import me.whereareiam.socialismus.module.network.api.NetworkResources;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotices;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Warden on SocialismusNetwork: the staff on every node learns of a broken rule. Only touched while SocialismusNetwork
 * is installed, since its API is reachable only then.
 */
public final class WardenNetwork {
	private final StaffNotices notices;
	private final NetworkNotices network;

	private WardenNetwork(@NotNull Injector injector, @NotNull NetworkService network) {
		this.notices = injector.getInstance(StaffNotices.class);
		this.network = new NetworkNotices(network, notices);

		notices.use(this.network);
	}

	/**
	 * Puts Warden on the network SocialismusNetwork registered.
	 *
	 * @param resources Socialismus's resources, where SocialismusNetwork registered the network
	 * @param injector  Warden's injector
	 * @return Warden on the network, or empty when the network is not registered
	 */
	public static @NotNull Optional<WardenNetwork> attach(@NotNull ResourceRegistry resources, @NotNull Injector injector) {
		return resources.get(NetworkResources.NETWORK).map(network -> new WardenNetwork(injector, network));
	}

	/**
	 * Takes Warden off the network: back to telling only the staff on this server.
	 */
	public void detach() {
		notices.use(null);
		network.close();
	}
}
