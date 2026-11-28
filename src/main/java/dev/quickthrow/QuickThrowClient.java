package dev.quickthrow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Quick Throw (solo cliente).
 *
 * No salta el cooldown del servidor (eso no se puede). Lo que hace es guardar tu clic
 * de uso mientras el objeto esta en cooldown y lanzarlo en el primer tick en que el
 * cooldown termina, en vez de obligarte a volver a hacer clic.
 * Solo envia el paquete normal de "usar objeto" y solo cuando el cooldown local ya acabo.
 */
public class QuickThrowClient implements ClientModInitializer {
    /** Cuantos ticks se recuerda un clic (4 ticks = 200 ms). */
    private static final int BUFFER_TICKS = 4;

    private InteractionHand bufferedHand = null;
    private int bufferAge = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
    }

    private void onEndTick(Minecraft mc) {
        LocalPlayer player = mc.player;
      if (player == null || mc.gameMode == null) {
            bufferedHand = null;
            return;
        }

        boolean useDown = mc.options.keyUse.isDown();

        // Guardar el clic si el objeto lanzable esta en cooldown
        if (useDown) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (isThrowable(stack) && player.getCooldowns().isOnCooldown(stack)) {
                    bufferedHand = hand;
                    bufferAge = 0;
                    break;
                }
            }
        }

        if (bufferedHand == null) {
            return;
        }

        ItemStack held = player.getItemInHand(bufferedHand);
        if (!isThrowable(held) || bufferAge > BUFFER_TICKS) {
            bufferedHand = null;
            return;
        }
        bufferAge++;

        // Cooldown terminado: lanzar en este mismo tick
        if (!player.getCooldowns().isOnCooldown(held)) {
            InteractionHand hand = bufferedHand;
            bufferedHand = null;
            InteractionResult result = mc.gameMode.useItem(player, hand);
            if (result.consumesAction()) {
                player.swing(hand);
            }
        }
    }

    private static boolean isThrowable(ItemStack stack) {
        return stack.is(Items.ENDER_PEARL)
                || stack.is(Items.SNOWBALL)
                || stack.is(Items.EGG)
                || stack.is(Items.BLUE_EGG)
                || stack.is(Items.BROWN_EGG)
                || stack.is(Items.WIND_CHARGE)
                || stack.is(Items.EXPERIENCE_BOTTLE)
                || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION);
    }
}
package dev.quickthrow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Quick Throw (solo cliente).
 *
 * No salta el cooldown del servidor (eso no se puede). Guarda tu clic de uso mientras el
 * objeto esta en cooldown y lo lanza en el primer tick en que el cooldown termina.
 * Si cambias de objeto, el clic guardado se descarta.
 */
public class QuickThrowClient implements ClientModInitializer {
    /** Cuantos ticks se recuerda un clic (4 ticks = 200 ms). */
    private static final int BUFFER_TICKS = 4;

    private InteractionHand bufferedHand = null;
    private Item bufferedItem = null;
    private int bufferAge = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
    }

    private void clearBuffer() {
        bufferedHand = null;
        bufferedItem = null;
    }

    private void onEndTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) {
            clearBuffer();
            return;
        }

        boolean useDown = mc.options.keyUse.isDown();

        // Guardar el clic (y que objeto era) si el lanzable esta en cooldown
        if (useDown) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (isThrowable(stack) && player.getCooldowns().isOnCooldown(stack)) {
                    bufferedHand = hand;
                    bufferedItem = stack.getItem();
                    bufferAge = 0;
                    break;
                }
            }
        }

        if (bufferedHand == null) {
            return;
        }

        ItemStack held = player.getItemInHand(bufferedHand);

        // Si cambiaste de objeto o se paso el tiempo, descartar el clic
        if (held.getItem() != bufferedItem || bufferAge > BUFFER_TICKS) {
            clearBuffer();
            return;
        }
        bufferAge++;

        // Cooldown terminado: lanzar en este mismo tick
        if (!player.getCooldowns().isOnCooldown(held)) {
            InteractionHand hand = bufferedHand;
            clearBuffer();
            InteractionResult result = mc.gameMode.useItem(player, hand);
            if (result.consumesAction()) {
                player.swing(hand);
            }
        }
    }

    private static boolean isThrowable(ItemStack stack) {
        return stack.is(Items.ENDER_PEARL)
                || stack.is(Items.SNOWBALL)
                || stack.is(Items.EGG)
                || stack.is(Items.BLUE_EGG)
                || stack.is(Items.BROWN_EGG)
                || stack.is(Items.WIND_CHARGE)
                || stack.is(Items.EXPERIENCE_BOTTLE)
                || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION);
    }
}
