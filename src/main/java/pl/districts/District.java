package pl.districts;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public record District(
        int id,
        String name,
        NamedTextColor color,
        String description,
        List<PotionEffect> effects,
        List<ItemStack> kit
) {
}
