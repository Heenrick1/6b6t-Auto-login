package com.example.addon;

import meteordevelopment.meteorclient.settings.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings shown in the "6b6t Login" tab. Saved to config/meteor-6b6t-login.properties. */
public class LoginSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("meteor-6b6t-login.properties");

    public final Settings settings = new Settings();
    private final SettingGroup sg = settings.getDefaultGroup();
    private boolean loading;

    public final Setting<Boolean> enabled = sg.add(new BoolSetting.Builder()
        .name("enabled")
        .description("Master switch: log in automatically and walk to a nether portal.")
        .defaultValue(true)
        .onChanged(v -> save())
        .build());

    public final Setting<String> password = sg.add(new StringSetting.Builder()
        .name("password")
        .description("Password used for /login and /register.")
        .defaultValue("")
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

    public void load() {
        if (!Files.exists(FILE)) return;
        loading = true;
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            enabled.set(Boolean.parseBoolean(p.getProperty("enabled", "true")));
            password.set(p.getProperty("password", ""));
            autoRegister.set(Boolean.parseBoolean(p.getProperty("auto-register", "true")));
            pathToPortal.set(Boolean.parseBoolean(p.getProperty("path-to-portal", "true")));
            pathDelay.set(Integer.parseInt(p.getProperty("path-delay", "100")));
        } catch (Exception ignored) {
        } finally {
            loading = false;
        }
    }

    public void save() {
        if (loading) return;
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled.get()));
        p.setProperty("password", password.get());
        p.setProperty("auto-register", String.valueOf(autoRegister.get()));
        p.setProperty("path-to-portal", String.valueOf(pathToPortal.get()));
        p.setProperty("path-delay", String.valueOf(pathDelay.get()));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "6b6t Auto Login Portal");
        } catch (IOException ignored) {
        }
    }
}
