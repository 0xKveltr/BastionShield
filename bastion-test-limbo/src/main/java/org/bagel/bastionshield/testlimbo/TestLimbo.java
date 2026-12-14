package org.bagel.bastionshield.testlimbo;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import java.nio.file.*;
import java.io.IOException;

public final class TestLimbo extends JavaPlugin implements Listener {
    @Override public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("verify").setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player player)) return true;
            try {
                Files.writeString(Path.of(System.getProperty("user.home"), ".bastion-local-verify"), "local-test");
                player.sendMessage("Verification passed. Connecting...");
                player.transfer("127.0.0.1", 25565);
            } catch (IOException e) {
                player.sendMessage("Verification unavailable.");
                getLogger().warning(e.toString());
            }
            return true;
        });
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage("BastionShield local test: type /verify");
    }
}
