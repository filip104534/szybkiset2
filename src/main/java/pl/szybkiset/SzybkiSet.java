package pl.szybkiset;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class SzybkiSet implements ClientModInitializer {
    // Numeracja slotow ekwipunku: 5-8 zbroja, 9-35 plecak, 36-44 hotbar, 45 druga reka
    private static final int HOTBAR_INDEX = 3;              // slot nr 4 (liczone od 0)
    private static final int MENU_SLOT = 36 + HOTBAR_INDEX;

    static Config config;
    private static int lastSlot = -1;       // skad ostatnio wzielismy rzecz
    private static boolean openMenu = false;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping swapKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Zamien ze slotem 4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "Szybki Set"));
        KeyMapping menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Otworz menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "Szybki Set"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // jedno nacisniecie = najwyzej jedna zamiana
            boolean swap = false;
            while (swapKey.consumeClick()) swap = true;
            if (swap) swap(client);

            while (menuKey.consumeClick()) openMenu = true;
            if (openMenu) {
                openMenu = false;
                client.setScreen(new MenuScreen());
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                literal("sset")
                        // menu otwieramy w nastepnym ticku, bo czat po komendzie sie zamyka
                        .executes(ctx -> { openMenu = true; return 1; })
                        .then(literal("menu").executes(ctx -> { openMenu = true; return 1; }))
                        .then(literal("ustaw").executes(ctx -> { assign(Minecraft.getInstance()); return 1; }))
                        .then(literal("wyczysc").executes(ctx -> { clear(); say("Wyczyszczono."); return 1; }))
                        .then(literal("info").executes(ctx -> { say(current()); return 1; }))
                        .then(literal("pomoc").executes(ctx -> {
                            say("/sset menu, /sset ustaw, /sset wyczysc, /sset info. J = zamiana, K = menu");
                            return 1;
                        }))));
    }

    static String current() {
        return config.itemId.isEmpty() ? "Nic nie przypisano." : "Przypisane: " + config.itemName;
    }

    static void assign(Minecraft client) {
        if (client.player == null) return;
        ItemStack stack = client.player.getMainHandItem();
        if (stack.isEmpty()) {
            say("Wez rzecz do reki i sprobuj ponownie.");
            return;
        }
        config.itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        config.itemName = stack.getHoverName().getString();
        config.save();
        lastSlot = -1;
        say(current());
    }

    static void clear() {
        config.itemId = "";
        config.itemName = "";
        config.save();
        lastSlot = -1;
    }

    private static boolean matches(ItemStack stack) {
        return !stack.isEmpty()
                && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(config.itemId)
                && stack.getHoverName().getString().equals(config.itemName);
    }

    private static void swap(Minecraft client) {
        var player = client.player;
        if (player == null || client.gameMode == null || player.isSpectator()) return;
        if (player.containerMenu != player.inventoryMenu) return; // otwarta skrzynka itp.
        if (config.itemId.isEmpty()) {
            say("Najpierw przypisz rzecz: /sset ustaw");
            return;
        }

        var menu = player.inventoryMenu;
        int source = -1;
        if (matches(menu.getSlot(MENU_SLOT).getItem())) {
            source = lastSlot; // rzecz jest juz na slocie 4: cofamy zamiane
        } else {
            for (int i = 5; i <= 45; i++) {
                if (i != MENU_SLOT && matches(menu.getSlot(i).getItem())) {
                    source = i;
                    break;
                }
            }
        }
        if (source == -1) {
            say("Nie ma czego zamienic.");
            return;
        }

        // to samo, co najechanie na slot w eq i wcisniecie "4"
        client.gameMode.handleInventoryMouseClick(menu.containerId, source, HOTBAR_INDEX, ClickType.SWAP, player);
        lastSlot = source;
    }

    static void say(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal(text), true);
    }
}
