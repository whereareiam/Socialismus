package me.whereareiam.socialismus.module.roomster.network;

import com.google.inject.Injector;
import me.whereareiam.socialismus.module.network.api.NetworkResources;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.room.UniqueNames;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Roomster on SocialismusNetwork: a message travels with its room to every node, members on every node hear what
 * happens in their rooms, and rooms made at the same moment on two nodes keep names of their own. The rooms themselves
 * are shared by Socialismus's stores. Only touched while SocialismusNetwork is installed, since its API is reachable
 * only then.
 */
public final class RoomsterNetwork {
	private final Newsroom newsroom;
	private final UniqueNames names;
	private final NetworkService network;
	private final NetworkNews news;

	private RoomsterNetwork(@NotNull Injector injector, @NotNull NetworkService network) {
		this.newsroom = injector.getInstance(Newsroom.class);
		this.names = injector.getInstance(UniqueNames.class);
		this.network = network;
		this.news = new NetworkNews(network, newsroom);

		network.carry(RoomReference.ATTRIBUTE);
		newsroom.use(news);
		names.watch();
	}

	/**
	 * Puts Roomster on the network SocialismusNetwork registered.
	 *
	 * @param resources Socialismus's resources, where SocialismusNetwork registered the network
	 * @param injector  Roomster's injector
	 * @return Roomster on the network, or empty when the network is not registered
	 */
	public static @NotNull Optional<RoomsterNetwork> attach(@NotNull ResourceRegistry resources, @NotNull Injector injector) {
		return resources.get(NetworkResources.NETWORK).map(network -> new RoomsterNetwork(injector, network));
	}

	/**
	 * Takes Roomster off the network: back to telling only the players this server hosts.
	 */
	public void detach() {
		names.close();
		newsroom.use(null);
		news.close();
		network.drop(RoomReference.ATTRIBUTE);
	}
}
