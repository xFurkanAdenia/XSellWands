package org.xfurkanadenia.xsellwands.listener;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.api.event.ItemSellEvent;
import org.xfurkanadenia.xsellwands.file.Locale;
import org.xfurkanadenia.xsellwands.manager.SellwandManager;
import org.xfurkanadenia.xsellwands.api.model.Item;
import org.xfurkanadenia.xsellwands.api.model.SellWand;
import org.xfurkanadenia.xsellwands.api.utils.SellWandUtils;
import org.xfurkanadenia.xsellwands.utils.Utils;

import java.text.NumberFormat;
import java.util.Map;

public class ClickListener implements Listener {
    @EventHandler
    public void onChestClick(PlayerInteractEvent e) {
        if(e.getItem() == null) return;
        XSellWands plugin = XSellWands.getInstance();
        SellwandManager sellwandManager = plugin.getSellwandManager();
        Map<String, SellWand> sellWands = sellwandManager.getSellWands();
        Locale locale = plugin.getLocale();
        Economy econ = plugin.getVaultIntegration().getEconomy();
        Map<ItemStack, Item> items = plugin.getSellwandManager().getItems();

        Player p = e.getPlayer();
        Block block = e.getClickedBlock();
        Action action = e.getAction();
        SellWand sellWand = new SellWand(e.getItem());

        if(action == Action.RIGHT_CLICK_BLOCK && block != null && block.getState() instanceof Container && sellWand.getItemStack() != null ) {
                if(plugin.getConfig().getStringList("container-blacklist").contains(block.getType().toString())) return;
                e.setCancelled(true);
                Container container = (Container) block.getState();
                Inventory containerInventory;
                if(container.getType() == Material.ENDER_CHEST) containerInventory = p.getEnderChest();
                else containerInventory = container.getInventory();
                double earnedMoney = 0.0;
                int selledItems = 0;
                if (sellWand.getRemainingUsage() < SellWandUtils.getContainerUseCost(container)) {
                    locale.sendMessage(p, "wand-uses-not-enough");
                    return;
                }

                for(ItemStack is : containerInventory.getContents()) {
                    if(is == null || is.getType() == Material.AIR) continue;

                    ItemStack is2 = is.clone();
                    is2.setAmount(1);

                    if(items.containsKey(is2)) {
                        ItemSellEvent event = new ItemSellEvent(p, is, sellWands.get(SellWandUtils.getSellWandId(is2)));
                        plugin.getServer().getPluginManager().callEvent(event);
                        if(event.isCancelled()) {
                            continue;
                        }

                        Item item = items.get(is2);
                        is2.setAmount(is.getAmount());
                        containerInventory.removeItem(is2);
                        double earned = is2.getAmount() * item.getPrice();
                        earnedMoney += earned * SellWandUtils.getTotalSellMultiplier(sellWand, container);
                        selledItems += is.getAmount();
                    }
                }

                econ.depositPlayer(p, earnedMoney * sellWand.getSellMultiplier());
                if (selledItems > 0) {
                    locale.sendMessage(p, "sell-container", Map.of(
                            "earned", String.valueOf(earnedMoney),
                            "earned_formatted", NumberFormat.getInstance().format(earnedMoney),
                            "selled_items", String.valueOf(selledItems),
                            "selled_items_formatted", NumberFormat.getInstance().format(selledItems)
                    ));
                    sellWand.damage(SellWandUtils.getContainerUseCost(container));
                    if (
                            sellWand.getRemainingUsage() <= 0
                            && plugin.getConfig().getBoolean("remove-wand-on-uses-finish")
                    ) {
                        p.getInventory().removeItem(sellWand.getItemStack());
                        locale.sendMessage(p, "wand-removed-uses-end", Utils.getSellWandPlaceholders(sellWand, Map.of()));
                    }
                }
                else
                    locale.sendMessage(p, "not-have-sellable-item");
            }

    }
}