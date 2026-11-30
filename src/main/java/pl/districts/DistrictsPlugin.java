package pl.districts;

import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class DistrictsPlugin extends JavaPlugin {

    private DistrictManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new DistrictManager(this);
        manager.load();

        getServer().getPluginManager().registerEvents(new DistrictListener(this, manager), this);

        DistrictCommand playerCommand = new DistrictCommand(manager);
        PluginCommand dystrykt = getCommand("dystrykt");
        if (dystrykt != null) {
            dystrykt.setExecutor(playerCommand);
            dystrykt.setTabCompleter(playerCommand);
        }

        AdminCommand adminCommand = new AdminCommand(manager);
        PluginCommand adystrykt = getCommand("adystrykt");
        if (adystrykt != null) {
            adystrykt.setExecutor(adminCommand);
            adystrykt.setTabCompleter(adminCommand);
        }

        getServer().getScheduler().runTaskTimer(this, manager::applyEffectsToAll, 40L, 100L);

        for (Player player : getServer().getOnlinePlayers()) {
            manager.refresh(player);
        }

        getLogger().info("Załadowano " + manager.all().size() + " dystryktów z konfiguracji.");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.save();
        }
    }
}
