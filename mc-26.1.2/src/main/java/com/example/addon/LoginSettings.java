package com.example.addon;

import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.accounts.Account;
import meteordevelopment.meteorclient.systems.accounts.Accounts;
import meteordevelopment.meteorclient.systems.accounts.types.CrackedAccount;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Properties;

/**
 * Settings shown in the "6b6t Login" tab.
 * Saved to config/meteor-6b6t-login.properties (not Meteor's own NBT config,
 * so the file format stays the same across Minecraft/mapping versions).
 */
public class LoginSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("meteor-6b6t-login.properties");
    private static final Path IMPORT_FILE = FabricLoader.getInstance().getConfigDir().resolve("6b6t-accounts.txt");

    public final Settings settings = new Settings();
    private final SettingGroup sg = settings.getDefaultGroup();
    private boolean loading;

    public final Setting<Boolean> enabled = sg.add(new BoolSetting.Builder()
        .name("enabled")
        .description("Master switch: log in automatically and walk to a nether portal.")
        .defaultValue(true)
        .onChanged(v -> save())
        .build());

    public final Setting<List<String>> accounts = sg.add(new StringListSetting.Builder()
        .name("accounts")
        .description("One account per line: username:password. The line matching the account you're currently logged in as is used.")
        .defaultValue(new ArrayList<>())
        .onChanged(v -> save())
        .build());

    public final Setting<Boolean> autoRegister = sg.add(new BoolSetting.Builder()
        .name("auto-register")
        .description("Also answer /register prompts (password is sent twice).")
        .defaultValue(true)
        .onChanged(v -> save())
        .build());

    public final Setting<Boolean> pathToPortal = sg.add(new BoolSetting.Builder()
        .name("path-to-portal")
        .description("After logging in, use Baritone to walk to the nearest known nether portal.")
        .defaultValue(true)
        .onChanged(v -> save())
        .build());

    public final Setting<Integer> pathDelay = sg.add(new IntSetting.Builder()
        .name("path-delay")
        .description("Ticks to wait after logging in before pathing (20 ticks = 1 second).")
        .defaultValue(100)
        .min(0)
        .sliderMax(400)
        .onChanged(v -> save())
        .build());

    /**
     * Looks up the password for a given username in the accounts list.
     * Lines are "username:password"; matching is case-insensitive on the username.
     * Returns null if no line matches, or the matching line has no password.
     */
    public String findPassword(String username) {
        if (username == null || username.isEmpty()) return null;

        for (String line : accounts.get()) {
            int i = line.indexOf(':');
            if (i < 0) continue;

            String user = line.substring(0, i).trim();
            String pass = line.substring(i + 1).trim();

            if (user.equalsIgnoreCase(username) && !pass.isEmpty()) return pass;
        }

        return null;
    }

    /**
     * Adds a Cracked account to Meteor's own Accounts list (the same list the
     * Accounts tab shows) for every username in the accounts list that isn't
     * already there. Returns how many were added.
     */
    public int importAccountsIntoMeteor() {
        int added = 0;

        for (String line : accounts.get()) {
            int i = line.indexOf(':');
            String user = (i < 0 ? line : line.substring(0, i)).trim();
            if (user.isEmpty()) continue;

            boolean exists = false;
            for (Account<?> existing : Accounts.get()) {
                if (existing.getUsername().equalsIgnoreCase(user)) {
                    exists = true;
                    break;
                }
            }
            if (exists) continue;

            Accounts.get().add(new CrackedAccount(user));
            added++;
        }

        return added;
    }

    /**
     * Bulk-loads accounts from config/6b6t-accounts.txt (one "username:password" per line,
     * lines starting with # are ignored). Existing entries keep their place in the list and
     * get their password updated if the file has a different one; new usernames are appended.
     * If the file doesn't exist yet, a template is created and the method returns a message
     * telling the user to edit it and import again.
     */
    public String importAccountsFromFile() {
        if (!Files.exists(IMPORT_FILE)) {
            try {
                Files.writeString(IMPORT_FILE,
                    "# One account per line: username:password\n" +
                    "# Lines starting with # are ignored.\n" +
                    "# Edit this file, save it, then click Import again.\n");
            } catch (IOException ignored) {
            }
            return "Created " + IMPORT_FILE.getFileName() + " in your config folder - edit it, then import again";
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(IMPORT_FILE);
        } catch (IOException e) {
            return "Could not read " + IMPORT_FILE.getFileName();
        }

        // Keyed by lowercase username so re-importing updates existing entries instead of duplicating them.
        LinkedHashMap<String, String> merged = new LinkedHashMap<>();
        for (String line : accounts.get()) {
            int i = line.indexOf(':');
            if (i < 0) continue;
            String user = line.substring(0, i).trim();
            if (!user.isEmpty()) merged.put(user.toLowerCase(), line);
        }

        int added = 0, updated = 0, skipped = 0;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            int i = line.indexOf(':');
            if (i < 0) {
                skipped++;
                continue;
            }

            String user = line.substring(0, i).trim();
            String pass = line.substring(i + 1).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                skipped++;
                continue;
            }

            String key = user.toLowerCase();
            String entry = user + ":" + pass;

            if (merged.containsKey(key)) {
                if (!merged.get(key).equals(entry)) updated++;
            } else {
                added++;
            }
            merged.put(key, entry);
        }

        accounts.set(new ArrayList<>(merged.values()));

        StringBuilder result = new StringBuilder("Imported: " + added + " added, " + updated + " updated");
        if (skipped > 0) result.append(", ").append(skipped).append(" skipped (bad format)");
        return result.toString();
    }

    public void load() {
        if (!Files.exists(FILE)) return;

        loading = true;
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);

            enabled.set(Boolean.parseBoolean(p.getProperty("enabled", "true")));
            autoRegister.set(Boolean.parseBoolean(p.getProperty("auto-register", "true")));
            pathToPortal.set(Boolean.parseBoolean(p.getProperty("path-to-portal", "true")));
            pathDelay.set(Integer.parseInt(p.getProperty("path-delay", "100")));

            List<String> list = new ArrayList<>();
            String joined = p.getProperty("accounts", "");
            if (!joined.isEmpty()) {
                for (String line : joined.split("\n")) {
                    if (!line.isBlank()) list.add(line);
                }
            }
            accounts.set(list);
        } catch (Exception ignored) {
            // Corrupt or missing config: keep defaults.
        } finally {
            loading = false;
        }
    }

    public void save() {
        if (loading) return;

        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled.get()));
        p.setProperty("auto-register", String.valueOf(autoRegister.get()));
        p.setProperty("path-to-portal", String.valueOf(pathToPortal.get()));
        p.setProperty("path-delay", String.valueOf(pathDelay.get()));
        p.setProperty("accounts", String.join("\n", accounts.get()));

        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "6b6t Auto Login Portal");
        } catch (IOException ignored) {
        }
    }
}
