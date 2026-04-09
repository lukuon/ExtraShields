package dev.imb11.shields.items.custom;

import dev.imb11.shields.items.ShieldsItemTags;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ShieldPatchKitItem extends Item {
    public ShieldPatchKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        ItemStack repairKitStack = player.getItemInHand(usedHand);
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.PASS;
        }

        ItemStack shieldStack = canUse(player, usedHand);

        if (shieldStack != null) {
            // If the shield is already at max damage, don't use the item.
            if (shieldStack.getMaxDamage() == shieldStack.getDamageValue()) {
                return InteractionResult.PASS;
            }
            var cooldowns = player.getCooldowns();
            if (cooldowns.isOnCooldown(repairKitStack)) return InteractionResult.PASS;
            // 1 minute between uses.
            cooldowns.addCooldown(repairKitStack, 20 * 60);
            shieldStack.set(DataComponents.MAX_DAMAGE, (int) Math.floor(shieldStack.getMaxDamage() - 0.25 * shieldStack.getMaxDamage()));

            // Repair to max durability.
            shieldStack.setDamageValue(0);

            // Damage the patch kit by 1 durability.
            repairKitStack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(repairKitStack));

            player.playSound(SoundEvents.UI_LOOM_TAKE_RESULT, 1.0F, 1.0F);

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    public ItemStack canUse(Player player, InteractionHand usedHand) {
        var cooldowns = player.getCooldowns();
        if (cooldowns.isOnCooldown(player.getItemInHand(usedHand))) return null;
        if (usedHand == InteractionHand.MAIN_HAND) {
            // Check if shield is in off-hand, and whether shield is more than 25% damaged.
            ItemStack offhandStack = player.getOffhandItem();
            if (offhandStack.is(ShieldsItemTags.CONVENTIONAL_SHIELDS)) {
                if (offhandStack.getDamageValue() > 0.25 * offhandStack.getMaxDamage()) {
                    return offhandStack;
                }
            }
        } else {
            // Check if shield is in main-hand, and whether shield is more than 25% damaged.
            ItemStack mainhandStack = player.getMainHandItem();
            if (mainhandStack.is(ShieldsItemTags.CONVENTIONAL_SHIELDS)) {
                if (mainhandStack.getDamageValue() > 0.25 * mainhandStack.getMaxDamage()) {
                    return mainhandStack;
                }
            }
        }
        return null;
    }
}
