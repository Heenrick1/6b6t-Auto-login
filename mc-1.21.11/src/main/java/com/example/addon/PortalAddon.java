package com.example.addon;

import com.example.addon.gui.LoginTab;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.gui.tabs.Tabs;

public class PortalAddon extends MeteorAddon {
    public static LoginSettings CONFIG;

    @Override
    public void onInitialize() {
        CONFIG = new LoginSettings();
        CONFIG.load();

        // Adds a "6b6t Login" tab next to Config / GUI / Baritone etc.
        Tabs.add(new LoginTab(CONFIG));

        MeteorClient.EVENT_BUS.subscribe(new LoginHandler(CONFIG));
    }

    @Override
    public void onRegisterCategories() {
    }

    @Override
    public String getPackage() {
        return "com.example.addon";
    }
}
