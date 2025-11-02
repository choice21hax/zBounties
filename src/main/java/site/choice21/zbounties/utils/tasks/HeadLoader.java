package site.choice21.zbounties.utils.tasks;

import site.choice21.zbounties.zBounties;
import site.choice21.zbounties.ui.Head;
import site.choice21.zbounties.ui.PlayerSkin;
import site.choice21.zbounties.ui.QueuedHead;
import site.choice21.zbounties.ui.SkinManager;
import site.choice21.zbounties.ui.gui.CompatabilityUtils;
import site.choice21.zbounties.ui.gui.GUI;
import site.choice21.zbounties.ui.gui.GUIOptions;
import site.choice21.zbounties.ui.gui.PlayerGUInfo;
import site.choice21.zbounties.utils.LoggedPlayers;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HeadLoader extends CancelableTask{
    private int maxRequests = 100;
    private final ItemStack[] fetchedHeads;
    private final List<QueuedHead> heads;
    private final PlayerGUInfo guInfo;
    private final Player player;
    private final Map<UUID, ItemStack> savedHeads;

    public HeadLoader(Player player, PlayerGUInfo guInfo, List<QueuedHead> heads, Map<UUID, ItemStack> savedHeads) {
        super();
        fetchedHeads = new ItemStack[heads.size()];
        this.player = player;
        this.guInfo = guInfo;
        this.heads = heads;
        this.savedHeads = savedHeads;
    }

    @Override
    public void run() {
        boolean[] headsToUpdate = new boolean[heads.size()];
        int i = 0;
        for (QueuedHead queuedHead : heads) {
            if (fetchedHeads[i] == null) {
                if (savedHeads.containsKey(queuedHead.uuid())) {
                    fetchedHeads[i] = savedHeads.get(queuedHead.uuid());
                    headsToUpdate[i] = true;
                } else {
                    if (SkinManager.isSkinLoaded(queuedHead.uuid())) {
                        PlayerSkin playerSkin = SkinManager.getSkin(queuedHead.uuid());
                        ItemStack head = copyItemText(queuedHead.itemStack(), Head.createPlayerSkull(queuedHead.uuid(), playerSkin.url()));
                        fetchedHeads[i] = head;
                        if (!SkinManager.isMissingSkin(playerSkin)) {
                            // do not update head if the skin is missing.
                            headsToUpdate[i] = true;
                            savedHeads.put(queuedHead.uuid(), head);
                        }
                    }
                }
            }
            i++;
        }

        // update inventory
        zBounties.getServerImplementation().entity(player).run(() -> {
            if (player.isOnline() && GUI.playerInfo.containsKey(player.getUniqueId())) {
                PlayerGUInfo currentInfo = GUI.playerInfo.get(player.getUniqueId());
                if (!currentInfo.guiType().equals(guInfo.guiType()) || currentInfo.page() != guInfo.page() || !currentInfo.title().equals(guInfo.title())) {
                    // no longer in same GUI
                    maxRequests = 0;
                    return;
                }
                GUIOptions guiOptions = GUI.getGUI(guInfo.guiType());
                if (guiOptions == null || CompatabilityUtils.getType(player) != guiOptions.getInventoryType()) {
                    // invalid guiOptions
                    maxRequests = 0;
                    return;
                }
                Inventory inventory = CompatabilityUtils.getTopInventory(player);
                ItemStack[] contents = inventory.getContents();
                for (int j = 0; j < Math.min(guiOptions.getPlayerSlots().size(), fetchedHeads.length); j++) {
                    QueuedHead head = heads.get(j);
                    if (!headsToUpdate[j] || !guiOptions.getPlayerSlots().contains(head.slot()))
                        continue;
                    contents[head.slot()] = fetchedHeads[j];
                }
                inventory.setContents(contents);
            } else {
                maxRequests = 0;
                zBounties.debugMessage("Player exited GUI while loading player heads.", false);
            }
        });
        // check if max requests hit
        if (maxRequests <= 0) {
            this.cancel();
            if (zBounties.isDebug()) {
                i = 0;
                for (QueuedHead queuedHead : heads) {
                    if (fetchedHeads[i] == null) {
                        zBounties.debugMessage("[zBountiesDebug] Timed out loading skin for " + LoggedPlayers.getPlayerName(queuedHead.uuid()), true);
                    }
                    i++;
                }
            }
        }
        maxRequests--;
        // check if all heads are loaded
        for (ItemStack itemStack : fetchedHeads)
            if (itemStack == null)
                return;
        this.cancel();
    }

    private ItemStack copyItemText(ItemStack from, ItemStack to) {
        ItemMeta fromMeta = from.getItemMeta();
        ItemMeta toMeta = to.getItemMeta();
        if (fromMeta == null || toMeta == null)
            return to;
        if (fromMeta.hasCustomModelData())
            toMeta.setCustomModelData(fromMeta.getCustomModelData());
        if (zBounties.isAboveVersion(21, 3) && fromMeta.hasItemModel())
            toMeta.setItemModel(fromMeta.getItemModel());
        if (fromMeta.hasDisplayName())
            toMeta.setDisplayName(fromMeta.getDisplayName());
        if (fromMeta.hasLore())
            toMeta.setLore(fromMeta.getLore());
        to.setItemMeta(toMeta);
        return to;
    }
}


