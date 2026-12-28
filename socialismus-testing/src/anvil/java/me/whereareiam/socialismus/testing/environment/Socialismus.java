package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.integration.junit.AnvilEnvironment;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.function.Consumer;

/**
 * Starts a fresh network with the packaged Socialismus around a test, on the {@link Platform} of the run; a test
 * whose network or {@link Platforms} leave that platform out is skipped, and so is one that belongs to another part of
 * the run.
 *
 * <pre>{@code
 * @Test
 * @Socialismus(configure = GlobalChat.class)
 * void reachesEveryone(ScenarioContext anvil) {
 * }
 * }</pre>
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@AnvilEnvironment(SocialismusScenarios.class)
@ExtendWith({PlatformCondition.class, JourneyPartCondition.class})
public @interface Socialismus {
	/**
	 * How the servers are connected and which of them run Socialismus.
	 */
	Network network() default Network.STANDALONE;

	/**
	 * Whether the network installs the bundle jar instead of its platform's jar. The bundle carries Paper and
	 * Velocity.
	 */
	boolean bundle() default false;

	/**
	 * A directory of the test resources that Socialismus's data directory starts from, such as the files an earlier
	 * version left, or blank for an empty one.
	 */
	String data() default "";

	/**
	 * Server plugins installed beside Socialismus in the {@code plugins/} of each server that runs it, such as one a
	 * module requires; a proxy gets none of them.
	 */
	Plugin[] plugins() default {};

	/**
	 * Modules installed in Socialismus's {@code modules/} directory.
	 */
	Module[] modules() default {};

	/**
	 * Altered module jars installed in {@code modules/} beside {@link #modules()}, for journeys about the module
	 * system.
	 */
	ModuleFixture[] moduleFixtures() default {};

	/**
	 * Containers Anvil runs as processes of the network, such as Redis for SocialismusRedis.
	 */
	Container[] containers() default {};

	/**
	 * Files Socialismus starts with, applied in order after {@link #data()}. Each class needs a constructor without
	 * parameters.
	 */
	Class<? extends Consumer<ServerFiles>>[] configure() default {};

	/**
	 * Listeners the proxy binds besides its game port, such as SocialismusLink's; files name them with Anvil's
	 * {@code ${anvil.process.proxy.host}} and {@code ${anvil.process.proxy.listener.<listener>}}.
	 */
	String[] proxyListeners() default {};

	/**
	 * Files only the proxy starts with, applied after {@link #configure()}, for a journey that tells the proxy's
	 * handling apart from its servers'.
	 */
	Class<? extends Consumer<ServerFiles>>[] proxyConfigure() default {};

	/**
	 * Whether Socialismus sends its statistics, to the {@link StatisticsReceiver} that stands for FastStats. They are off
	 * otherwise, so no journey reports to the real one.
	 */
	boolean statistics() default false;

	/**
	 * Whether players sign in with the accounts of {@link Accounts}, which the network's proxy verifies, instead of
	 * joining offline. It needs a network with a proxy, the only process whose session server Anvil can replace.
	 */
	boolean accounts() default false;

	/**
	 * Whether the network starts without any library and downloads each, as a new server of an admin does. Other networks
	 * start with every library, because each server that downloads asks Maven Central for dozens of files.
	 */
	boolean downloads() default false;
}
