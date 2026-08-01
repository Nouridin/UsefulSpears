package com.nouridin.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void onReleaseUsing(Level level, LivingEntity entity, int remainingTime, CallbackInfo ci) {

        ItemStack stack = (ItemStack) (Object) this;
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());

        if (itemId.getPath().endsWith("_spear") && entity instanceof Player player) {
            ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);

            if (chestStack.is(Items.ELYTRA)) {
                int i = stack.getUseDuration(entity) - remainingTime;
                if (i < 10) {
                    return;
                }

                float f = player.getYRot();
                float g = player.getXRot();
                float h = -Mth.sin(f * 0.017453292F) * Mth.cos(g * 0.017453292F);
                float k = -Mth.sin(g * 0.017453292F);
                float l = Mth.cos(f * 0.017453292F) * Mth.cos(g * 0.017453292F);
                float m = Mth.sqrt(h * h + k * k + l * l);

                float speed = 5.0F;
                h *= speed / m;
                k *= speed / m;
                l *= speed / m;

                player.push(h, k, l);

                if (player.onGround()) {
                    player.move(MoverType.SELF, new Vec3(0.0D, 1.1999999284744263D, 0.0D));
                }

                level.playSound(null, player, SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1.0F, 1.0F);

                if (!level.isClientSide() && !player.isCreative()) {
                    stack.setDamageValue(stack.getDamageValue() + 1);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        stack.shrink(1);
                        player.onEquippedItemBroken(stack.getItem(), EquipmentSlot.MAINHAND);
                    }
                }

                ci.cancel();
            }
        }
    }
}