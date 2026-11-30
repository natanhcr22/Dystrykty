
package pl.districts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class DistrictCommand implements TabExecutor {

    private final DistrictManager manager;

    public DistrictCommand(DistrictManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tej komendy może używać tylko gracz.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("pomoc")) {
            help(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "lista" -> {
                player.sendMessage(Component.text("Dostępne dystrykty:", NamedTextColor.GOLD));

                for (District d : manager.all()) {
                    player.sendMessage(Component.text(
                            d.id() + ". " + d.name() + " - " +
                            (manager.exists(d.id())
                                    ? manager.count(d.id()) + " członków"
                                    : "wolny"),
                            d.color()
                    ));
                }
            }

            case "info" -> {
                int id = args.length >= 2
                        ? parseId(args[1])
                        : manager.of(player.getUniqueId());

                District d = manager.get(id);

                if (d == null) {
                    player.sendMessage(Component.text("Nie znaleziono dystryktu.", NamedTextColor.RED));
                    return true;
                }

                player.sendMessage(Component.text("Dystrykt " + id + ": " + d.name(), d.color()));
                player.sendMessage(Component.text(d.description(), NamedTextColor.GRAY));
                player.sendMessage(Component.text("Członkowie: " + manager.count(id), NamedTextColor.YELLOW));
                player.sendMessage(Component.text(
                        "Lider: " + (manager.leader(id) == null
                                ? "brak"
                                : manager.nameOf(manager.leader(id))),
                        NamedTextColor.YELLOW
                ));
            }

            case "stworz" -> {
                if (args.length < 2) return usage(player);

                int id = parseId(args[1]);
                District d = manager.get(id);

                if (d == null || manager.exists(id)) {
                    player.sendMessage(Component.text(
                            "Ten dystrykt nie istnieje w konfiguracji lub jest zajęty.",
                            NamedTextColor.RED
                    ));
                    return true;
                }

                if (manager.of(player.getUniqueId()) != 0) {
                    player.sendMessage(Component.text("Już należysz do dystryktu.", NamedTextColor.RED));
                    return true;
                }

                manager.create(player, id);
                player.sendMessage(Component.text("Utworzono dystrykt " + d.name() + "!", NamedTextColor.GREEN));

                if (manager.spawn(id) != null) {
                    player.teleportAsync(manager.spawn(id));
                }
            }

            case "zapros" -> {
                if (args.length < 2) return usage(player);

                int id = manager.of(player.getUniqueId());

                if (id == 0 || !manager.isLeader(player.getUniqueId())) {
                    player.sendMessage(Component.text("Musisz być liderem dystryktu.", NamedTextColor.RED));
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);

                if (target == null) {
                    player.sendMessage(Component.text("Ten gracz jest offline.", NamedTextColor.RED));
                    return true;
                }

                if (manager.of(target.getUniqueId()) != 0) {
                    player.sendMessage(Component.text("Ten gracz już należy do dystryktu.", NamedTextColor.RED));
                    return true;
                }

                manager.invite(target.getUniqueId(), id);

                target.sendMessage(
                        Component.text("Zaproszenie do dystryktu " + id + ". ", NamedTextColor.GOLD)
                                .append(
                                        Component.text("[DOŁĄCZ]", NamedTextColor.GREEN)
                                                .clickEvent(ClickEvent.runCommand("/dystrykt dolacz " + id))
                                )
                );

                player.sendMessage(Component.text("Wysłano zaproszenie.", NamedTextColor.GREEN));
            }

            case "dolacz" -> {
                if (args.length < 2) return usage(player);

                int id = parseId(args[1]);

                if (manager.get(id) == null || !manager.exists(id)) {
                    player.sendMessage(Component.text("Ten dystrykt nie istnieje.", NamedTextColor.RED));
                    return true;
                }

                if (manager.of(player.getUniqueId()) != 0) {
                    player.sendMessage(Component.text("Już należysz do dystryktu.", NamedTextColor.RED));
                    return true;
                }

                if (manager.requireInvite() && !manager.hasInvite(player.getUniqueId(), id)) {
                    player.sendMessage(Component.text("Potrzebujesz zaproszenia od lidera.", NamedTextColor.RED));
                    return true;
                }

                manager.join(player, id);

                player.sendMessage(Component.text("Dołączono do dystryktu!", NamedTextColor.GREEN));

                manager.broadcast(
                        id,
                        Component.text(player.getName() + " dołączył do dystryktu.", NamedTextColor.YELLOW)
                );

                if (manager.spawn(id) != null) {
                    player.teleportAsync(manager.spawn(id));
                }
            }

            case "opusc" -> {
                DistrictManager.LeaveResult result = manager.leave(player);

                if (result == null) {
                    player.sendMessage(Component.text("Nie należysz do dystryktu.", NamedTextColor.RED));
                    return true;
                }

                if (result.deleted()) {
                    player.sendMessage(Component.text("Dystrykt został usunięty.", NamedTextColor.YELLOW));
                } else if (result.newLeader() != null) {
                    player.sendMessage(Component.text(
                            "Opuszczasz dystrykt. Nowym liderem jest " +
                                    manager.nameOf(result.newLeader()) + ".",
                            NamedTextColor.YELLOW
                    ));
                } else {
                    player.sendMessage(Component.text("Opuszczasz dystrykt.", NamedTextColor.YELLOW));
                }
            }

            case "tp" -> {
                int id = manager.of(player.getUniqueId());

                if (id == 0) {
                    player.sendMessage(Component.text("Nie należysz do dystryktu.", NamedTextColor.RED));
                    return true;
                }

                if (!player.hasPermission("districts.tp")) {
                    player.sendMessage(Component.text("Nie masz uprawnień.", NamedTextColor.RED));
                    return true;
                }

                if (manager.spawn(id) == null) {
                    player.sendMessage(Component.text("Spawn dystryktu nie został ustawiony.", NamedTextColor.RED));
                    return true;
                }

                player.teleportAsync(manager.spawn(id));
            }

            default -> help(player);
        }

        return true;
    }

    private boolean usage(Player player) {
        player.sendMessage(Component.text("Użycie: /dystrykt pomoc", NamedTextColor.RED));
        return true;
    }

    private int parseId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void help(Player player) {
        player.sendMessage(Component.text("=== DYSTRYKTY ===", NamedTextColor.GOLD));
        player.sendMessage(Component.text("/dystrykt lista", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt info [numer]", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt stworz <numer>", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt zapros <nick>", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt dolacz <numer>", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt opusc", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/dystrykt tp", NamedTextColor.YELLOW));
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
            out.addAll(List.of(
                    "pomoc", "lista", "info", "stworz",
                    "zapros", "dolacz", "opusc", "tp"
            ));
        } else if (args.length == 2 &&
                (args[0].equalsIgnoreCase("stworz")
                        || args[0].equalsIgnoreCase("dolacz"))) {

            for (District d : manager.all()) {
                if (!manager.exists(d.id())) {
                    out.add(String.valueOf(d.id()));
                }
            }

        } else if (args.length == 2 && args[0].equalsIgnoreCase("zapros")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                out.add(p.getName());
            }
        }

        return out;
    }
}
