package site.choice21.zbounties.ui;

import site.choice21.zbounties.zBounties;
import site.choice21.zbounties.ui.gui.PlayerGUInfo;
import site.choice21.zbounties.utils.LoggedPlayers;
import site.choice21.zbounties.utils.tasks.HeadLoader;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

import java.util.*;

public class HeadFetcher {
    private static final Map<UUID, ItemStack> savedHeads = new HashMap<>();

    public void loadHeads(Player player, PlayerGUInfo guInfo, List<QueuedHead> heads) {
        HeadLoader headLoader = new HeadLoader(player, guInfo, heads, savedHeads);
        headLoader.setTaskImplementation(zBounties.getServerImplementation().async().runAtFixedRate(headLoader, 1, 4));
    }


    public static ItemStack getUnloadedHead(UUID uuid) {
        if (savedHeads.containsKey(uuid))
            return savedHeads.get(uuid);
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        assert meta != null;
        try {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer(uuid));
        } catch (NullPointerException e) {
            if (zBounties.getServerVersion() >= 18) {
                try {
                    PlayerProfile profile = Bukkit.createPlayerProfile(uuid, LoggedPlayers.getPlayerName(uuid));
                    meta.setOwnerProfile(profile);
                } catch (IllegalArgumentException ignored) {
                    // The name of the profile is longer than 16 characters
                    zBounties.debugMessage("Could not get an unloaded head for: " + LoggedPlayers.getPlayerName(uuid), true);
                }
            }
        }
        head.setItemMeta(meta);
        return head;
    }
}


