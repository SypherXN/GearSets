package dev.gearsets.item;

import dev.gearsets.config.GearSet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * Builds set pieces: display name, membership/slot persistent-data tags, and optional leather tint.
 * No attribute modifiers or unbreakable flag are added; those would be gameplay changes outside
 * the configured set bonuses.
 */
public final class ItemFactory {

    private ItemFactory() {
    }

    public static ItemStack create(
            GearSet set, GearSet.Piece piece, NamespacedKey setKey, NamespacedKey pieceKey) {
        ItemStack item = new ItemStack(piece.material());
        item.editMeta(meta -> {
            TextColor nameColor = set.display().itemNameColor()
                    ? set.display().color()
                    : NamedTextColor.WHITE;
            meta.itemName(Component.text(piece.name(), nameColor));
            meta.getPersistentDataContainer().set(setKey, PersistentDataType.STRING, set.id());
            meta.getPersistentDataContainer().set(pieceKey, PersistentDataType.STRING, pieceTag(piece.slot()));
            if (set.display().leatherTint() && meta instanceof LeatherArmorMeta leather) {
                leather.setColor(Color.fromRGB(set.display().color().value()));
            }
        });
        return item;
    }

    public static String pieceTag(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> "head";
            case CHEST -> "chest";
            case LEGS -> "legs";
            case FEET -> "feet";
            default -> throw new IllegalArgumentException("not an armour slot: " + slot);
        };
    }
}
