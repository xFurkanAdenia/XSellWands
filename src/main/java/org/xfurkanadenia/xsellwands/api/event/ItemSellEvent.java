package org.xfurkanadenia.xsellwands.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.api.model.Item;
import org.xfurkanadenia.xsellwands.api.model.SellWand;

public class ItemSellEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled = false;
    private ItemStack itemStack;
    private Item item;
    private Player player;
    public ItemSellEvent(Player player, ItemStack itemStack, SellWand sellWand) {
        this.player = player;
        this.itemStack = itemStack;
        ItemStack itemClone = itemStack.clone();
        itemClone.setAmount(1);
        this.item = XSellWands.getInstance().getSellwandManager().getItems().get(itemClone);
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public ItemStack getItemstack() {
        return itemStack;
    }

    public Item getItem() {
        return item;
    }

    public Player getPlayer() {
        return player;
    }
}
