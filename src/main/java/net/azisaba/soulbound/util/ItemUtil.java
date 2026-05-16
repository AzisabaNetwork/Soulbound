package net.azisaba.soulbound.util;

import io.lumine.mythic.bukkit.MythicBukkit;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class ItemUtil {
    private static final Pattern SOULBOUND_REGEX = Pattern.compile(".*\\[Soulbound: (.+)].*");

    @Contract("null, _ -> null")
    public static @Nullable String getStringTag(@Nullable ItemStack stack, @NotNull String key) {
        if (stack == null || stack.getType().isAir()) return null;
        net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(stack);
        if (nms == null) return null;
        CustomData tag = nms.get(DataComponents.CUSTOM_DATA);
        if (tag == null) return null;
        return tag.copyTag().getString(key).orElse(null);
    }

    @Contract("null -> null")
    public static @Nullable String getMythicType(@Nullable ItemStack stack) {
        if(stack == null || stack.getType().isAir()) return null;
        return MythicBukkit.inst().getItemManager().getMythicTypeFromItem(stack);
    }

    @Contract("null -> null")
    public static @Nullable UUID getSoulbound(@Nullable ItemStack stack) {
        if (stack == null) return null;
        String uuid = getStringTag(stack, "soulbound");
        if (uuid != null && uuid.length() == 36) {
            return UUID.fromString(uuid);
        }
        List<String> lore = stack.getLore();
        if (lore != null) {
            for (String line : lore) {
                if (!line.contains("[Soulbound: ")) continue;
                if (line.matches(SOULBOUND_REGEX.pattern())) {
                    try {
                        return UUID.fromString(line.replaceAll(SOULBOUND_REGEX.pattern(), "$1"));
                    } catch (Exception ignored) {}
                }
            }
        }
        return null;
    }
}
