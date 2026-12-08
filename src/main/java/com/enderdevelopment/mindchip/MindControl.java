package com.enderdevelopment.mindchip;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MindControl {
    private static final Map<LivingEntity, UUID> CONTROLLED = new IdentityHashMap<>();

    private MindControl() {
    }

    public static void init() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof MindchipItem) || !(entity instanceof LivingEntity living)
                    || entity instanceof Player || level.isClientSide()) {
                return InteractionResult.PASS;
            }
            if (CONTROLLED.remove(living) != null) {
                player.sendSystemMessage(Component.literal("Mind control released."));
            } else {
                CONTROLLED.put(living, player.getUUID());
                player.sendSystemMessage(Component.literal("Mind control linked to "
                        + living.getType().getDescription().getString() + "."));
            }
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> CONTROLLED.entrySet().removeIf(entry -> {
            LivingEntity controlled = entry.getKey();
            if (!controlled.isAlive() || controlled.level().isClientSide()) {
                return true;
            }
            Player controller = server.getPlayerList().getPlayer(entry.getValue());
            if (controller == null || !controller.isAlive() || controller.level() != controlled.level()) {
                return true;
            }
            if (controlled instanceof Mob mob) {
                mob.setTarget(null);
                mob.getNavigation().moveTo(controller, 1.15D);
                mob.lookAt(controller, 30.0F, 30.0F);
            }
            return false;
        }));
    }
}
