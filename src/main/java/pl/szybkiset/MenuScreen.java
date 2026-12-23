package pl.szybkiset;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Szybki Set"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 30;
        addRenderableWidget(Button.builder(Component.literal("Przypisz rzecz z reki"),
                b -> SzybkiSet.assign(minecraft)).bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wyczysc"),
                b -> SzybkiSet.clear()).bounds(x, y + 24, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"),
                b -> onClose()).bounds(x, y + 48, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 70, 0xFFFFFF);
        g.drawCenteredString(font, SzybkiSet.current(), width / 2, height / 2 - 50, 0xFFFF55);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
