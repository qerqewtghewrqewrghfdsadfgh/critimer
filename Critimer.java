package com.example.critimer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class Critimer implements ClientModInitializer {
    /** Read by LocalPlayerMixin. */
    public static boolean suppressSprint = false;

    private boolean enabled = false;
    private boolean includeMobs = false;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("critimer", "main"));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.critimer.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_R, category));
        KeyMapping mobs = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.critimer.mobs", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                say(client, "Auto hit: " + (enabled ? "ON" : "OFF"));
            }
            while (mobs.consumeClick()) {
                includeMobs = !includeMobs;
                say(client, "Hit mobs too: " + (includeMobs ? "ON" : "OFF"));
            }
            tick(client);
        });
    }

    private void tick(Minecraft client) {
        suppressSprint = false;
        LocalPlayer player = client.player;
        if (!enabled || player == null || client.gameMode == null || client.screen != null) return;
        if (player.isSpectator() || player.isUsingItem()) return; // don't interrupt eating or blocking

        // Swords and axes only.
        if (!player.getMainHandItem().is(ItemTags.SWORDS) && !player.getMainHandItem().is(ItemTags.AXES)) return;

        // Only what the crosshair is already on, within normal reach.
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living) || !living.isAlive()) return;
        if (!includeMobs && !(target instanceof Player)) return;
        if (target.isSpectator() || player.isAlliedTo(target)) return;

        boolean critBlocked = player.isInWater() || player.onClimbable() || player.isPassenger()
                || player.hasEffect(MobEffects.BLINDNESS) || player.getAbilities().flying;

        Timing.Action action = Timing.decide(new Timing.State(
                player.getAttackStrengthScale(0.5f),
                player.onGround(),
                client.options.keyJump.isDown(),
                player.getDeltaMovement().y,
                player.fallDistance,
                critBlocked,
                player.isSprinting()));

        switch (action) {
            case HIT -> {
                client.gameMode.attack(player, target);
                player.swing(InteractionHand.MAIN_HAND);
            }
            case STOP_SPRINT -> suppressSprint = true;
            case WAIT -> { }
        }
    }

    private static void say(Minecraft client, String text) {
        if (client.player != null) client.player.displayClientMessage(Component.literal(text), true);
    }
}
