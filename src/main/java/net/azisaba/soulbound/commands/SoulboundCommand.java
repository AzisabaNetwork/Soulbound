package net.azisaba.soulbound.commands;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.azisaba.soulbound.Soulbound;
import net.azisaba.soulbound.util.ItemUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SoulboundCommand implements TabExecutor {
    public static final String BASE_PERMISSION = "soulbound.command";
    private final Soulbound plugin;

    public SoulboundCommand(Soulbound plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "/soulbound (reload|add|remove|list)");
            return true;
        }
        switch (args[0]) {
            case "reload":
                if(!sender.hasPermission(BASE_PERMISSION + ".reload")) return false;
                plugin.reloadConfig();
                break;
            case "add": {
                if(!sender.hasPermission(BASE_PERMISSION + ".add")) return false;
                Player player = (Player) sender;
                String mythicType = args.length > 1 ? args[1] : ItemUtil.getMythicType(player.getInventory().getItemInMainHand());
                if (mythicType != null) {
                    if (plugin.getSoulboundMythicItems().add(mythicType)) {
                        sender.sendMessage(ChatColor.GREEN + "Added " + mythicType);
                    } else {
                        sender.sendMessage(ChatColor.RED + mythicType + " is already in the list");
                    }
                }
                break;
            }
            case "remove": {
                if(!sender.hasPermission(BASE_PERMISSION + ".remove")) return false;
                Player player = (Player) sender;
                String mythicType = args.length > 1 ? args[1] : ItemUtil.getMythicType(player.getInventory().getItemInMainHand());
                if (mythicType != null) {
                    if (plugin.getSoulboundMythicItems().remove(mythicType)) {
                        sender.sendMessage(ChatColor.GREEN + "Removed " + mythicType);
                    } else {
                        sender.sendMessage(ChatColor.RED + mythicType + " is not in list");
                    }
                }
                break;
            }
            case "list":
                if(!sender.hasPermission(BASE_PERMISSION + ".list")) return false;
                sender.sendMessage(String.join(", ", plugin.getSoulboundMythicItems()));
                break;
            case "apply": {
                if(!sender.hasPermission(BASE_PERMISSION + ".apply")) return false;
                if (args.length == 1) {
                    sender.sendMessage(ChatColor.RED + "/soulbound apply <uuid or name>");
                    return true;
                }
                Player player = (Player) sender;
                ItemStack stack = player.getInventory().getItemInMainHand();
                if (stack.getType() == Material.AIR) {
                    player.sendMessage(ChatColor.RED + "あいてむもって");
                    return true;
                }
                //noinspection deprecation
                UUID uuid = args[1].length() == 36 ? UUID.fromString(args[1]) : Bukkit.getOfflinePlayer(args[1]).getUniqueId();
                net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(stack);
                if (nms == null) throw new RuntimeException("item is null?");
                CompoundTag tag = nms.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag())).copyTag();
                tag.putString("soulbound", uuid.toString());
                nms.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                player.getInventory().setItemInMainHand(CraftItemStack.asCraftMirror(nms));
                break;
            }
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Stream.of("reload", "add", "remove", "list", "apply").filter(s -> s.startsWith(args[0]) && sender.hasPermission(BASE_PERMISSION + "." + s)).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
