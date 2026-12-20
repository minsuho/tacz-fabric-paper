package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.IronAmmoBox;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class FabricIronAmmoBox {
    private static final String CONTENTS = "taczport_iron_ammo_box";

    private FabricIronAmmoBox() {
    }

    public static boolean isBox(ItemStack item) {
        Component name = item.get(DataComponents.CUSTOM_NAME);
        return item.is(Items.CHEST) && name != null && name.getContents() instanceof TranslatableContents translated
                && translated.getKey().equals(IronAmmoBox.NAME) && FabricCreativeAmmoBox.read(item) == null;
    }

    public static boolean secondaryClick(ItemStack box, Slot slot, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || slot.container != player.getInventory()
                || slot.getContainerSlot() >= 36 || box.getCount() != 1) {
            return false;
        }
        String creative = FabricCreativeAmmoBox.read(box);
        if (creative != null) {
            if (!CreativeAmmoBox.EMPTY.equals(creative)) {
                return false;
            }
            var type = FabricCreativeAmmoBox.sample(slot.getItem(), FabricWorkbench.catalog(serverPlayer.level().getServer()));
            if (type == null) {
                return false;
            }
            FabricCreativeAmmoBox.write(box, CreativeAmmoBox.bind(type));
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 1f);
            return true;
        }
        if (!isBox(box)) {
            return false;
        }
        AmmoType packAmmo = IronAmmoBox.packAmmo(FabricWorkbench.catalog(serverPlayer.level().getServer()));
        IronAmmoBox contents = read(box, packAmmo);
        if (contents == null) {
            return true;
        }
        ItemStack target = slot.getItem();
        if (target.isEmpty()) {
            if (contents.count() == 0) {
                return false;
            }
            int count = contents.withdrawalSize();
            ItemStack remainder = slot.safeInsert(GlockSingleplayerItems.ammo(contents.type(), count));
            int moved = count - remainder.getCount();
            if (moved > 0) {
                write(box, contents.withdraw(moved));
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 1f);
            }
            return true;
        }
        AmmoType type = packAmmo != null && GlockSingleplayerItems.matchesAmmo(target, packAmmo)
                ? packAmmo : GlockSingleplayerItems.ammoType(target);
        int count = contents.depositSize(type, target.getCount());
        if (count > 0) {
            ItemStack moved = slot.safeTake(count, count, player);
            if (!moved.isEmpty()) {
                write(box, new IronAmmoBox(type, contents.count() + moved.getCount()));
                player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 1f);
            }
        }
        return true;
    }

    static IronAmmoBox read(ItemStack box, AmmoType packAmmo) {
        if (!isBox(box) || box.getCount() != 1) {
            return null;
        }
        var data = box.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return data.contains(CONTENTS) ? IronAmmoBox.decode(data.getStringOr(CONTENTS, ""), packAmmo) : IronAmmoBox.EMPTY;
    }

    static void write(ItemStack box, IronAmmoBox contents) {
        CustomData.update(DataComponents.CUSTOM_DATA, box, tag -> {
            if (contents.count() == 0) {
                tag.remove(CONTENTS);
            } else {
                tag.putString(CONTENTS, contents.encode());
            }
        });
        box.set(DataComponents.MAX_STACK_SIZE, 1);
        box.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(contents.summary()),
                Component.literal(IronAmmoBox.DEPOSIT_HINT), Component.literal(IronAmmoBox.WITHDRAW_HINT))));
    }
}
