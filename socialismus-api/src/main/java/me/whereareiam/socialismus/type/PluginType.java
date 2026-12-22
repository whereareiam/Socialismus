package me.whereareiam.socialismus.type;

import lombok.Setter;

/**
 * Enumeration representing the type of plugin implementation being used.
 * This enum helps identify and manage different server platforms that
 * the plugin can run on.
 */
public enum PluginType {
	/**
	 * Represents an unknown or unsupported plugin type
	 */
	UNKNOWN,
	/**
	 * Represents a Spigot plugin implementation
	 */
	BUKKIT,
	/**
	 * Represents a Paper plugin implementation
	 */
	PAPER,
	/**
	 * Represents a Velocity proxy plugin implementation
	 */
	VELOCITY,
	/**
	 * Represents a NeoForge mod implementation
	 */
	NEOFORGE;

	/**
	 * The type of the running plugin, which its platform names as it starts.
	 */
	@Setter
	private static PluginType pluginType = UNKNOWN;

	/**
	 * Returns the type of the running plugin.
	 *
	 * @return the type; {@link #UNKNOWN} until the platform has named it
	 */
	public static PluginType getType() {
		return pluginType;
	}
}
