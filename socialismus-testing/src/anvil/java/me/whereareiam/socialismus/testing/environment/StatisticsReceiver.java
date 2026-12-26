package me.whereareiam.socialismus.testing.environment;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.LockSupport;
import java.util.zip.GZIPInputStream;

/**
 * Stands for FastStats: takes what the networks of {@link Socialismus#statistics()} send, so a journey sees exactly
 * what would leave a server. All networks of a run share it and are told apart by their server id.
 */
public final class StatisticsReceiver {
	private static final Duration TIMEOUT = Duration.ofSeconds(60);
	private static final Queue<Submission> RECEIVED = new ConcurrentLinkedQueue<>();
	private static final HttpServer SERVER = start();

	private StatisticsReceiver() {
	}

	/**
	 * Waits for the metrics a network sends the first time, half a minute after it started.
	 *
	 * @param anvil the running network
	 * @return the submission, as the JSON it was sent as
	 */
	@NotNull
	public static String metrics(@NotNull ScenarioContext anvil) {
		return received(anvil, "/v1/collect");
	}

	/**
	 * Waits for the errors a network reports the first time, half a minute after it started.
	 *
	 * @param anvil the running network
	 * @return the submission, as the JSON it was sent as
	 */
	@NotNull
	public static String errors(@NotNull ScenarioContext anvil) {
		return received(anvil, "/v1/error");
	}

	@NotNull
	static String address() {
		return "http://127.0.0.1:" + SERVER.getAddress().getPort();
	}

	/**
	 * Returns FastStats' settings with everything on, as it writes them itself on a server's first start.
	 *
	 * @param network the network's name, which its server id is made from
	 */
	@NotNull
	static String config(@NotNull String network) {
		return """
				enabled=true
				submitMetrics=true
				submitAdditionalMetrics=true
				submitErrors=true
				serverId=%s
				debug=false
				configVersion=3
				""".formatted(serverId(network));
	}

	private static String received(ScenarioContext anvil, String path) {
		String serverId = serverId(anvil.definition().name());
		long deadline = System.nanoTime() + TIMEOUT.toNanos();

		while (System.nanoTime() < deadline) {
			Optional<Submission> received = RECEIVED.stream()
					.filter(submission -> submission.path().equals(path) && submission.body().contains(serverId))
					.findFirst();
			if (received.isPresent()) return received.get().body();

			LockSupport.parkNanos(Duration.ofMillis(200).toNanos());
		}

		throw new AssertionError("The network sent nothing to " + path + " within " + TIMEOUT);
	}

	private static String serverId(String network) {
		return UUID.nameUUIDFromBytes(network.getBytes(StandardCharsets.UTF_8)).toString();
	}

	private static HttpServer start() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/", StatisticsReceiver::receive);
			server.start();

			return server;
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not stand in for FastStats", failure);
		}
	}

	private static void receive(HttpExchange exchange) throws IOException {
		try (exchange; InputStream body = new GZIPInputStream(exchange.getRequestBody())) {
			String text = new String(body.readAllBytes(), StandardCharsets.UTF_8);
			RECEIVED.add(new Submission(exchange.getRequestURI().getPath(), text));

			byte[] answer = "{}".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, answer.length);
			exchange.getResponseBody().write(answer);
		}
	}

	private record Submission(String path, String body) {
	}
}
