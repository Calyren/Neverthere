package dev.calyren.elsewhere;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Elsewhere.MODID)
public final class PlacesInventory {
    private static final String ITEMS = "Items";
    private static final int RESTORE_DELAY = 10;
    private static final Map<UUID, Integer> EXIT_TICKS = new HashMap<>();

    private static final TagKey<Item> SMUGGLED = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Elsewhere.MODID, "smuggled"));

    private PlacesInventory() {}

    @SubscribeEvent
    static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!isPlaces(event.getFrom()) && isPlaces(event.getTo())) save(player);
    }

    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isPlaces(player.level().dimension())) {
            save(player);
        }
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (!player.isAlive() || isPlaces(player.level().dimension())
                || !player.hasData(Elsewhere.SAVED_INVENTORY)) {
            EXIT_TICKS.remove(player.getUUID());
            return;
        }

        if (EXIT_TICKS.merge(player.getUUID(), 1, Integer::sum) >= RESTORE_DELAY) {
            EXIT_TICKS.remove(player.getUUID());
            restore(player);
        }
    }

    private static boolean isPlaces(ResourceKey<Level> dimension) {
        return dimension.location().getNamespace().equals(Elsewhere.PLACES);
    }

    private static void save(ServerPlayer player) {
        if (!Config.SEPARATE_INVENTORY.get() || player.hasData(Elsewhere.SAVED_INVENTORY)) return;

        returnLooseItems(player);
        Inventory inventory = player.getInventory();

        Map<Integer, ItemStack> smuggled = new HashMap<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(SMUGGLED)) {
                smuggled.put(i, inventory.removeItemNoUpdate(i));
            }
        }

        CompoundTag saved = new CompoundTag();
        saved.put(ITEMS, inventory.save(new ListTag()));
        player.setData(Elsewhere.SAVED_INVENTORY, saved);

        inventory.clearContent();
        smuggled.forEach(inventory::setItem);
        player.inventoryMenu.broadcastChanges();
    }

    private static void restore(ServerPlayer player) {
        if (!player.hasData(Elsewhere.SAVED_INVENTORY)) return;

        returnLooseItems(player);
        Inventory inventory = player.getInventory();
        List<ItemStack> collected = new ArrayList<>();
        Map<Integer, ItemStack> smuggled = new HashMap<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(SMUGGLED)) smuggled.put(i, stack.copy());
            else collected.add(stack.copy());
        }

        CompoundTag saved = player.getData(Elsewhere.SAVED_INVENTORY);
        inventory.clearContent();
        inventory.load(saved.getList(ITEMS, Tag.TAG_COMPOUND));
        player.removeData(Elsewhere.SAVED_INVENTORY);

        smuggled.forEach((slot, stack) -> {
            if (inventory.getItem(slot).isEmpty()) {
                inventory.setItem(slot, stack);
            } else {
                inventory.add(stack);
                if (!stack.isEmpty()) dropAtFeet(player, stack);
            }
        });
        player.inventoryMenu.broadcastChanges();

        collected.forEach(stack -> dropAtFeet(player, stack));
    }

    private static void dropAtFeet(ServerPlayer player, ItemStack stack) {
        ItemEntity item = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack);
        item.setDeltaMovement(Vec3.ZERO);
        item.setDefaultPickUpDelay();
        player.level().addFreshEntity(item);
    }

    private static void returnLooseItems(ServerPlayer player) {
        player.closeContainer();
        player.inventoryMenu.removed(player);
    }
}