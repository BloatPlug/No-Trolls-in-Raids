package com.NoTrollsInParty;

import com.google.inject.Provides;
import java.util.Arrays;
import net.runelite.api.Client;
import net.runelite.api.Ignore;
import net.runelite.api.GameState;
import net.runelite.api.ScriptID;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import javax.inject.Inject;

@PluginDescriptor(
        name = "No Trolls In Raids",
        description = "Highlights ignored players in red on raid/party interfaces",
        tags = {"raid", "ignore", "tob", "cox", "party"}
)
public class NoTrollsInRaidsPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private NoTrollsInRaidsConfig config;

    @Inject
    private ClientThread clientThread;

    Ignore[] ignoreList = null;

    private static final int[] TARGET_GROUPS = {
        InterfaceID.TobHud.UNIVERSE,
        InterfaceID.TobPartydetails.UNIVERSE,
        InterfaceID.ToplevelOsrsStretch.CONTROL,
        InterfaceID.Chatbox.UNIVERSE,
        InterfaceID.TobPartylist.UNIVERSE,
        InterfaceID.ToaPartylist.UNIVERSE,
        InterfaceID.ToaLobby.UNIVERSE,
        InterfaceID.ToaPartydetails.UNIVERSE
    };

    @Override
    protected void startUp()
    {
        clientThread.invokeLater(() ->
        {
            if (client.getGameState().getState() < GameState.LOGGED_IN.getState())
            {
                return false;
            }
            Ignore[] members = client.getIgnoreContainer().getMembers();
            ignoreList = Arrays.copyOf(members, members.length);
            return true;
        });
    }

    @SuppressWarnings("unused")
    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }

        for (int widget : TARGET_GROUPS)
        {

            Widget root = client.getWidget(widget);

            if (widget == InterfaceID.Chatbox.UNIVERSE && config.colorChat() == false)
            {
                continue;
            }

            if (root != null && !root.isHidden())
            {
                scanAndColor(root);
            }
        }
    }

    @SuppressWarnings("unused")
    @Subscribe
    public void onScriptPostFired(ScriptPostFired event)
    {
        if (event.getScriptId() == ScriptID.IGNORE_UPDATE)
        {
            Ignore[] members = client.getIgnoreContainer().getMembers();
            ignoreList = Arrays.copyOf(members, members.length);
        }
    }

    private void scanAndColor(Widget widget)
    {
        if (widget == null || widget.isHidden())
        {
            return;
        }

        String text = widget.getText();
        if (text != null && !text.isEmpty() && !text.equals("-"))
        {
            String newText = injectColorTags(text);

            if (!newText.equals(text))
            {
                widget.setText(newText);
            }
        }

        Widget[] staticChildren = widget.getStaticChildren();
        if (staticChildren != null)
        {
            for (Widget child : staticChildren) scanAndColor(child);
        }

        Widget[] dynamicChildren = widget.getDynamicChildren();
        if (dynamicChildren != null)
        {
            for (Widget child : dynamicChildren) scanAndColor(child);
        }

        Widget[] nestedChildren = widget.getNestedChildren();
        if (nestedChildren != null)
        {
            for (Widget child : nestedChildren) scanAndColor(child);
        }
    }

    private String injectColorTags(String text)
    {
        String result = text;
        if (result.contains("<col=ff0000>"))
        {
            return result;
        }

        for (Ignore ignoreEntry : ignoreList)
        {
            if (ignoreEntry == null || ignoreEntry.getName() == null) continue;

            String ignoredName = ignoreEntry.getName().replace("\u00A0", " ").trim();
            if (ignoredName.isEmpty()) continue;

            if (result.toLowerCase().contains(ignoredName.toLowerCase()))
            {
                result = result.replaceAll(
                        "(?i)" + java.util.regex.Pattern.quote(ignoredName),
                        "<col=ff0000>$0</col>"
                );
            }
        }
        return result;
    }

    @SuppressWarnings("unused")
    @Provides
    NoTrollsInRaidsConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(NoTrollsInRaidsConfig.class);
    }
}