package net.azisaba.soulbound.util;

import io.lumine.mythic.bukkit.MythicBukkit;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ItemUtil {
    public static final NamespacedKey SOULBOUND_KEY = new NamespacedKey("soulbound", "soulbound");
    private static final Pattern SOULBOUND_BRACKET_REGEX = Pattern.compile(".*\\[Soulbound: ([0-9a-fA-F-]{36})\\].*");
    private static final Pattern SOULBOUND_ANGLE_REGEX = Pattern.compile(".*<([0-9a-fA-F-]{36})>.*");
    private static final Pattern UUID_PATTERN = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    @Contract("null, _ -> null")
    public static @Nullable String getStringTag(@Nullable ItemStack stack, @NotNull String key) {
        if (stack == null || stack.getType().isAir()) return null;

        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            NamespacedKey nKey = key.equalsIgnoreCase("soulbound") ? SOULBOUND_KEY : NamespacedKey.fromString(key.contains(":") ? key : "soulbound:" + key.toLowerCase());
            if (nKey != null && pdc.has(nKey, PersistentDataType.STRING)) {
                String val = pdc.get(nKey, PersistentDataType.STRING);
                if (val != null && !val.isEmpty()) return val;
            }
        }

        net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(stack);
        if (nms == null) return null;
        CustomData customData = nms.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            String val = tag.getString(key).orElse(null);
            if (val != null && !val.isEmpty()) return val;

            if (tag.contains("PublicBukkitValues")) {
                CompoundTag pbv = tag.getCompound("PublicBukkitValues").orElse(null);
                if (pbv != null) {
                    String pbvVal = pbv.getString(key.contains(":") ? key : "soulbound:" + key.toLowerCase()).orElse(null);
                    if (pbvVal != null && !pbvVal.isEmpty()) return pbvVal;
                    if (pbv.contains(key)) {
                        String directPbv = pbv.getString(key).orElse(null);
                        if (directPbv != null && !directPbv.isEmpty()) return directPbv;
                    }
                }
            }
        }

        return null;
    }

    @Contract("null -> null")
    public static @Nullable String getMythicType(@Nullable ItemStack stack) {
        if(stack == null || stack.getType().isAir()) return null;
        return MythicBukkit.inst().getItemManager().getMythicTypeFromItem(stack);
    }

    @Contract("null -> null")
    public static @Nullable UUID getSoulbound(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return null;
        String uuid = getStringTag(stack, "soulbound");
        if (uuid != null && uuid.length() == 36) {
            try {
                return UUID.fromString(uuid);
            } catch (IllegalArgumentException ignored) {}
        }

        List<String> lore = stack.getLore();
        if (lore != null) {
            for (String line : lore) {
                if (!line.contains("Soulbound") && !line.contains("soulbound") && !line.contains("<")) continue;
                Matcher bracketMatcher = SOULBOUND_BRACKET_REGEX.matcher(line);
                if (bracketMatcher.matches()) {
                    try {
                        return UUID.fromString(bracketMatcher.group(1));
                    } catch (Exception ignored) {}
                }
                Matcher angleMatcher = SOULBOUND_ANGLE_REGEX.matcher(line);
                if (angleMatcher.matches()) {
                    try {
                        return UUID.fromString(angleMatcher.group(1));
                    } catch (Exception ignored) {}
                }
                Matcher uuidMatcher = UUID_PATTERN.matcher(line);
                if (uuidMatcher.find()) {
                    try {
                        return UUID.fromString(uuidMatcher.group());
                    } catch (Exception ignored) {}
                }
            }
        }
        return null;
    }

    public static @NotNull ItemStack applySoulbound(@NotNull ItemStack stack, @NotNull UUID uuid) {
        if (stack.getType().isAir()) return stack;

        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(SOULBOUND_KEY, PersistentDataType.STRING, uuid.toString());
            stack.setItemMeta(meta);
        }

        net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(stack);
        if (nms != null) {
            CompoundTag tag = nms.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag())).copyTag();
            tag.putString("soulbound", uuid.toString());
            nms.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            return CraftItemStack.asCraftMirror(nms);
        }

        return stack;
    }
}
