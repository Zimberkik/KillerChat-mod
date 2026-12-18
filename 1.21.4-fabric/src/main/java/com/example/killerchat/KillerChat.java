package com.example.killerchat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Environment(EnvType.CLIENT)
public class KillerChat implements ClientModInitializer {

    public static final String MOD_ID = "killerchat";

    private static final Map<UUID, String> KILLERS =
            Collections.synchronizedMap(new LinkedHashMap<>());

    private static KeyBinding sendKey;
    private static boolean wasDead = false;
    private static ClientWorld lastWorld = null;

    @Override
    public void onInitializeClient() {
        sendKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killerchat.send",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.killerchat"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            // САМЫЙ НАДЁЖНЫЙ сброс: сменился мир → новая игра
            ClientWorld currentWorld = client.world;
            if (currentWorld != lastWorld) {
                KILLERS.clear();
                lastWorld = currentWorld;
            }

            // Сброс при возрождении после смерти
            boolean nowDead = client.player.isDead() || client.player.getHealth() <= 0f;
            if (wasDead && !nowDead) {
                KILLERS.clear();
            }
            wasDead = nowDead;

            // Отправка сообщений по клавише
            while (sendKey.wasPressed()) {
                sendKillerMessages(client);
            }

            if (client.world == null) return;

            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;

                if (player.getMainHandStack().getItem() == Items.IRON_SWORD) {
                    KILLERS.put(player.getUuid(), player.getName().getString());
                }
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            KILLERS.clear();
            wasDead = false;
            lastWorld = null;
        });

        // Сброс при новой игре по ключевым словам в чате
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            String lower = message.getString().toLowerCase();
            boolean newRound =
                    lower.contains("роль:") || lower.contains("role:")
                 || lower.contains("получит нож")     // "получит нож через: 5 сек" — за 5 сек до старта
                 || lower.contains("получил нож")     // "получил нож!" — старт
                 || lower.contains("получили нож")
                 || lower.contains("нож появится")
                 || lower.contains("murderer received")
                 || lower.contains("murderer will")
                 || lower.contains("вы - ") || lower.contains("you are")
                 || lower.contains("новая игра") || lower.contains("new game");
            if (newRound) {
                KILLERS.clear();
            }
        });
    }

    private void sendKillerMessages(MinecraftClient client) {
        if (client.player == null || client.player.networkHandler == null) return;

        if (KILLERS.isEmpty()) {
            client.player.sendMessage(
                    Text.literal("[KillerChat] ").formatted(Formatting.AQUA)
                            .append(Text.literal("Никто ещё не помечен.").formatted(Formatting.GRAY)),
                    false);
            return;
        }

        for (String nickname : KILLERS.values()) {
            client.player.networkHandler.sendChatMessage(nickname + " убийца");
        }
    }
}