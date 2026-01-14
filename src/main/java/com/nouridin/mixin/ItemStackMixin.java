package com.nouridin.mixin;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "onStoppedUsing", at = @At("HEAD"), cancellable = true)
    private void onStoppedUsing(World world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        String itemId = Registries.ITEM.getId(stack.getItem()).getPath();

        if (itemId.endsWith("_spear") && user instanceof PlayerEntity playerEntity) {
            ItemStack chestStack = playerEntity.getEquippedStack(EquipmentSlot.CHEST);
            if (chestStack.isOf(Items.ELYTRA)) {
                int i = stack.getMaxUseTime(user) - remainingUseTicks;
                if (i < 10) {
                    return;
                }

                float f = playerEntity.getYaw();
                float g = playerEntity.getPitch();
                float h = -MathHelper.sin(f * 0.017453292F) * MathHelper.cos(g * 0.017453292F);
                float k = -MathHelper.sin(g * 0.017453292F);
                float l = MathHelper.cos(f * 0.017453292F) * MathHelper.cos(g * 0.017453292F);
                float m = MathHelper.sqrt(h * h + k * k + l * l);
                float speed = 5.0F;
                h *= speed / m;
                k *= speed / m;
                l *= speed / m;
                playerEntity.addVelocity(h, k, l);

                if (playerEntity.isOnGround()) {
                    playerEntity.move(net.minecraft.entity.MovementType.SELF, new Vec3d(0.0D, 1.1999999284744263D, 0.0D));
                }
                
                world.playSoundFromEntity(null, playerEntity, SoundEvents.ITEM_TRIDENT_RIPTIDE_3.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);

                // Manual damage handling, with creative mode check
                if (!world.isClient() && !playerEntity.isCreative()) {
                    stack.setDamage(stack.getDamage() + 1);
                    if (stack.getDamage() >= stack.getMaxDamage()) {
                        stack.decrement(1);
                        // Fix for sendEquipmentBreakStatus signature
                        user.sendEquipmentBreakStatus(stack.getItem(), EquipmentSlot.MAINHAND);
                    }
                }

                ci.cancel();
            }
        }
    }
}
