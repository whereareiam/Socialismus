package me.whereareiam.socialismus.lifecycle;

/**
 * The phases Socialismus starts in, in the order they run. Every {@link RuntimeLifecycle} names the phase it belongs
 * to; Socialismus starts all lifecycles of a phase before the first one of the next phase, and stops them phase by
 * phase in reverse.
 */
public enum StartupPhase {
	/** The log of Socialismus is connected to the server console, so whatever starts after it can report a problem. */
	LOGGING,
	/** The data directory is migrated to the current layout and the configuration documents are loaded. */
	CONFIGURATION,
	/** The language files are read, once the data directory is migrated. */
	TEXTS,
	/** The integrations with other plugins on the server start, such as PlaceholderAPI and PacketEvents. */
	INTEGRATIONS,
	/** The core starts: the chats, the chat workers and the commands. */
	RUNTIME,
	/** The modules are loaded and enabled. */
	MODULES,
	/** The conditions of the core are bound to their places, now that the modules have registered their condition types. */
	CONDITIONS,
	/** Socialismus starts handling players: listeners, the welcome banner and update checks. */
	CONNECTIONS
}
