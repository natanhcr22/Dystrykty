package pl.districts;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class DistrictListener implements Listener {

    private final DistrictsPlugin plugin;
    private final DistrictManager manager;

    public DistrictListener(DistrictsPlugin plugin, DistrictManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        manager.refresh(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        int id = manager.of(event.getPlayer().getUniqueId());
        if (id == 0) {
            return;
        }

        if (!event.isBedSpawn() && !event.isAnchorSpawn()) {
            Location spawn = manager.spawn(id);
            if (spawn != null) {
                event.setRespawnLocation(spawn);
            }
        }

        plugin.getServer().getScheduler().runTask(
                plugin,
                () -> manager.refresh(event.getPlayer())
        );
    }
}
