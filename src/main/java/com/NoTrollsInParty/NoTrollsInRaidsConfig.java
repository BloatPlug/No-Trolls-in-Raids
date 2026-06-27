package com.NoTrollsInParty;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("notrollsinraids")
public interface NoTrollsInRaidsConfig extends Config
{
	@ConfigItem(
		keyName = "colorChat",
		name = "Recolor chat",
		description = "Recolor ignored names in chat"
	)
	default boolean colorChat()
	{
		return true;
	}
}