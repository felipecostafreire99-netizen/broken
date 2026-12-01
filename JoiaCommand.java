package com.joias.plugin.commands;

import com.joias.plugin.gems.GemItemFactory;
import com.joias.plugin.gems.GemType;
import com.joias.plugin.gui.GemGUI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JoiaCommand implements CommandExecutor, TabCompleter {

    private final GemGUI gemGUI;

    public JoiaCommand(GemGUI gemGUI) {
        this.gemGUI = gemGUI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return usage(sender);
        }

        switch (args[0].toLowerCase()) {
            case "menu" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cApenas jogadores podem abrir o menu.");
                    return true;
                }
                gemGUI.open(player);
                return true;
            }
            case "give" -> {
                return handleGive(sender, args);
            }
            default -> {
                return usage(sender);
            }
        }
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage("§cApenas operadores podem dar joias.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage("§cUso: /joia give <jogador> <joia>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cJogador não encontrado ou offline.");
            return true;
        }

        GemType type = GemType.fromId(args[2]);
        if (type == null) {
            sender.sendMessage("§cJoia inválida. Opções: " + gemIds());
            return true;
        }

        target.getInventory().addItem(GemItemFactory.createGemItem(type));
        sender.sendMessage("§aVocê deu a joia " + type.getDisplayName() + " §apara " + target.getName() + ".");
        target.sendMessage("§aVocê recebeu a joia " + type.getDisplayName() + "§a!");
        return true;
    }

    private boolean usage(CommandSender sender) {
        sender.sendMessage("§7Uso: §f/joia menu §7| §f/joia give <jogador> <joia>");
        return true;
    }

    private String gemIds() {
        return Arrays.stream(GemType.values()).map(GemType::getId).collect(Collectors.joining(", "));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            options.addAll(List.of("menu", "give"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                options.add(p.getName());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (GemType type : GemType.values()) {
                options.add(type.getId());
            }
        }

        String current = args[args.length - 1].toLowerCase();
        return options.stream().filter(o -> o.toLowerCase().startsWith(current)).collect(Collectors.toList());
    }
}
