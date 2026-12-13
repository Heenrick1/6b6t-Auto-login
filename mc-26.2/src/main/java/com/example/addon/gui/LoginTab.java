package com.example.addon.gui;

import com.example.addon.LoginSettings;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.WindowTabScreen;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import net.minecraft.client.gui.screens.Screen;

public class LoginTab extends Tab {
    private final LoginSettings cfg;

    public LoginTab(LoginSettings cfg) {
        super("6b6t Login");
        this.cfg = cfg;
    }

    @Override
    public TabScreen createScreen(GuiTheme theme) {
        return new LoginScreen(theme, this, cfg);
    }

    @Override
    public boolean isScreen(Screen screen) {
        return screen instanceof LoginScreen;
    }

    private static class LoginScreen extends WindowTabScreen {
        private final LoginSettings cfg;

        public LoginScreen(GuiTheme theme, Tab tab, LoginSettings cfg) {
            super(theme, tab);
            this.cfg = cfg;
            cfg.settings.onActivated();
        }

        @Override
        public void initWidgets() {
            add(theme.settings(cfg.settings)).expandX();

            WButton importFileButton = add(theme.button("Import accounts from 6b6t-accounts.txt")).expandX().widget();
            importFileButton.action = () -> importFileButton.set(cfg.importAccountsFromFile());

            WButton importButton = add(theme.button("Import usernames into Meteor's account list")).expandX().widget();
            importButton.action = () -> {
                int added = cfg.importAccountsIntoMeteor();
                importButton.set(added == 0
                    ? "No new accounts to import"
                    : "Imported " + added + " account" + (added == 1 ? "" : "s"));
            };
        }

        @Override
        public void tick() {
            super.tick();
            cfg.settings.tick(window, theme);
        }
    }
}
