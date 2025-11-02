package site.choice21.zbounties.ui.gui.display_items;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import site.choice21.zbounties.features.LanguageOptions;
import site.choice21.zbounties.features.settings.money.NumberFormatting;
import site.choice21.zbounties.ui.gui.GUI;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a currency item in the GUI
 */
public class CurrencyItem implements DisplayItem, AmountItem {
    private final UUID owningPlayer;
    private final double amount;
    private final List<String> additionalLore;

    public CurrencyItem(UUID owningPlayer, double amount, List<String> additionalLore) {
        this.owningPlayer = owningPlayer;
        this.amount = amount;
        this.additionalLore = additionalLore != null ? new ArrayList<>(additionalLore) : new ArrayList<>();
    }

    @Override
    public ItemStack getFormattedItem(Player player, String headName, List<String> lore, int customModelData, String itemModel) {
        // Get the player who owns this currency item
        OfflinePlayer owner = Bukkit.getOfflinePlayer(owningPlayer);
        
        // Create the item using the general currency item
        String[] replacements = new String[]{
                owner.getName() != null ? owner.getName() : "Unknown",
                NumberFormatting.formatNumber(amount),
                "", "", "", ""
        };
        
        ItemStack item = GUI.getGeneralCurrencyItem().getFormattedItem(player, replacements);
        if (item == null) return null;
        
        // Set the display name and lore
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Set display name with amount formatted
            String displayName = LanguageOptions.parse(
                    "&6" + NumberFormatting.formatNumber(amount),
                    player
            );
            meta.setDisplayName(displayName);
            
            // Add additional lore if any
            List<String> itemLore = new ArrayList<>();
            if (lore != null) {
                itemLore.addAll(lore);
            }
            if (!additionalLore.isEmpty()) {
                if (!itemLore.isEmpty()) {
                    itemLore.add("");
                }
                itemLore.addAll(additionalLore);
            }
            
            // Parse color codes in lore
            if (!itemLore.isEmpty()) {
                meta.setLore(itemLore.stream()
                        .map(line -> LanguageOptions.parse(line, player))
                        .collect(Collectors.toList()));
            }
            
            item.setItemMeta(meta);
        }
        
        return item;
    }

    @Override
    public String parseText(String text, Player player) {
        if (text == null) return "";
        
        OfflinePlayer owner = Bukkit.getOfflinePlayer(owningPlayer);
        String ownerName = owner.getName() != null ? owner.getName() : "Unknown";
        
        return text.replace("%player%", ownerName)
                .replace("%amount%", NumberFormatting.formatNumber(amount));
    }

    public UUID getOwningPlayer() {
        return owningPlayer;
    }

    @Override
    public double getAmount() {
        return amount;
    }
}
