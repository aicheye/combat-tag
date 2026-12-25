package name.modid;

import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

public class CombatCooldownManager {
    private static void punishEnderPearlCooldown(ServerPlayer player) {
        ItemCooldowns ItemCDM = player.getCooldowns();
        ItemCDM.addCooldown(new ItemStack(Items.ENDER_PEARL), Config.COMBAT_TP_COOLDOWN);
    }

    private static void punishChorusFruitCooldown(ServerPlayer player) {
        ItemCooldowns ItemCDM = player.getCooldowns();
        ItemCDM.addCooldown(new ItemStack(Items.CHORUS_FRUIT), Config.COMBAT_TP_COOLDOWN);
    }

    private static void punishTpCooldown(ServerPlayer player) {
        punishEnderPearlCooldown(player);
        punishChorusFruitCooldown(player);
    }

    private static void punishNotchAppleCooldown(ServerPlayer player) {
        ItemCooldowns ItemCDM = player.getCooldowns();
        ItemCDM.addCooldown(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), Config.COMBAT_NOTCH_APPLE_COOLDOWN);
    }

    public static void tagCooldowns(ServerPlayer player) {
        if (Config.ENABLE_INSTANT_TP_PUNISH) {
            punishTpCooldown(player);
        }

        if (Config.ENABLE_INSTANT_NOTCH_APPLE_PUNISH) {
            punishNotchAppleCooldown(player);
        }
    }

    private static boolean activeItemMatches(ServerPlayer player, Item item) {
        return (player.getUsedItemHand().equals(InteractionHand.MAIN_HAND) &&
                player.getMainHandItem().getItem().equals(item)) ||
                (player.getUsedItemHand().equals(InteractionHand.OFF_HAND) &&
                        player.getOffhandItem().getItem().equals(item));
    }

    public static void consumeCooldowns(ServerPlayer player) {
        if (Config.ENABLE_NOTCH_APPLE_PUNISH) {
            if (activeItemMatches(player, Items.ENCHANTED_GOLDEN_APPLE)) {
                punishNotchAppleCooldown(player);
            }
        }

        if (Config.ENABLE_TP_PUNISH) {
            if (activeItemMatches(player, Items.CHORUS_FRUIT)) {
                punishChorusFruitCooldown(player);
            }
        }
    }
}
