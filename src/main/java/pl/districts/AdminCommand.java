package pl.districts;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class AdminCommand implements TabExecutor {

    private final DistrictManager manager;

    public AdminCommand(DistrictManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("districts.admin")) {
            sender.sendMessage("§cNie masz uprawnień.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§6/adystrykt reload");
            sender.sendMessage("§6/adystrykt usun <numer>");
            sender.sendMessage("§6/adystrykt ustawspawn <numer>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                manager.reload();
                sender.sendMessage("§aPrzeładowano konfigurację dystryktów.");
            }

            case "usun" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUżycie: /adystrykt usun <numer>");
                    return true;
                }

                int id = parseId(args[1]);

                if (manager.get(id) == null || !manager.exists(id)) {
                    sender.sendMessage("§cTen dystrykt nie istnieje.");
                    return true;
                }

                manager.delete(id);
                sender.sendMessage("§aUsunięto dystrykt " + id + ".");
            }

            case "ustawspawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cTej komendy może używać tylko gracz.");
                    return true;
                }

                if (args.length < 2) {
                    sender.sendMessage("§cUżycie: /adystrykt ustawspawn <numer>");
                    return true;
                }

                int id = parseId(args[1]);

                if (manager.get(id) == null) {
                    sender.sendMessage("§cNie ma takiego dystryktu w konfiguracji.");
                    return true;
                }

                Location location = player.getLocation();
                manager.setSpawn(id, location);

                sender.sendMessage("§aUstawiono spawn dystryktu " + id + ".");
            }

            default -> {
                sender.sendMessage("§cNieznana komenda.");
            }
        }

        return true;
    }

    private int parseId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            out.addAll(List.of("reload", "usun", "ustawspawn"));
        } else if (args.length == 2 &&
                (args[0].equalsIgnoreCase("usun")
                        || args[0].equalsIgnoreCase("ustawspawn"))) {
            for (District d : manager.all()) {
                if (args[0].equalsIgnoreCase("ustawspawn") || manager.exists(d.id())) {
                    out.add(String.valueOf(d.id()));
                }
            }
        }

        return out;
    }
}
