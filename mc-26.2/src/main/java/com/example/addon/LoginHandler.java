package com.example.addon;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.utils.BlockOptionalMeta;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/** Always-on logic (no module): answers the login prompt for the current account, then paths to a nether portal. */
public class LoginHandler {
    private final LoginSettings cfg;

    private boolean credentialsSent;
    private boolean finished;
    private int cooldown;
    private int delayTimer;
    private int retryTimer;

    public LoginHandler(LoginSettings cfg) {
        this.cfg = cfg;
    }

    @EventHandler
    private void onGameJoined(GameJoinedEvent event) {
        credentialsSent = false;
        finished = false;
        cooldown = 0;
        delayTimer = 0;
        retryTimer = 0;
    }

    @EventHandler
    private void onMessage(ReceiveMessageEvent event) {
        if (!cfg.enabled.get() || cooldown > 0 || mc.getConnection() == null || mc.getUser() == null) return;

        String username = mc.getUser().getName();
        String pw = cfg.findPassword(username);
        if (pw == null) return; // No matching username:password entry for this account.

        String text = event.getMessage().getString().toLowerCase();

        if (cfg.autoRegister.get() && text.contains("/register")) {
            mc.getConnection().sendCommand("register " + pw + " " + pw);
            onCredentialsSent();
        } else if (text.contains("/login")) {
            mc.getConnection().sendCommand("login " + pw);
            onCredentialsSent();
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.level == null) return;
        if (cooldown > 0) cooldown--;
        if (!cfg.enabled.get() || !credentialsSent || finished || !cfg.pathToPortal.get()) return;

        if (delayTimer > 0) {
            delayTimer--;
            return;
        }

        IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();

        if (mc.level.dimension() == Level.NETHER) {
            baritone.getPathingBehavior().cancelEverything();
            finished = true;
            return;
        }

        if (retryTimer > 0) {
            retryTimer--;
            return;
        }

        if (!baritone.getPathingBehavior().isPathing()) {
            baritone.getGetToBlockProcess().getToBlock(new BlockOptionalMeta(Blocks.NETHER_PORTAL));
            retryTimer = 100;
        }
    }

    private void onCredentialsSent() {
        credentialsSent = true;
        cooldown = 40;
        delayTimer = cfg.pathDelay.get();
        retryTimer = 0;
    }
}
