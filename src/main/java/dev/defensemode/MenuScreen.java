package dev.defensemode;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int row;

    public MenuScreen() {
        super(Text.literal("Defense Mode"));
    }

    @Override
    protected void init() {
        row = 0;
        toggle("Lock ke Player", () -> DefenseClient.lockPlayer, () -> {
            DefenseClient.lockPlayer = !DefenseClient.lockPlayer;
            if (DefenseClient.lockPlayer) DefenseClient.lockMob = false;
        });
        button("Pilih Player ▼", () -> client.setScreen(new PickScreen(this, true)));
        toggle("Lock ke Mob", () -> DefenseClient.lockMob, () -> {
            DefenseClient.lockMob = !DefenseClient.lockMob;
            if (DefenseClient.lockMob) DefenseClient.lockPlayer = false;
        });
        button("Pilih Mob ▼ (" + DefenseClient.selectedMobs.size() + ")",
                () -> client.setScreen(new PickScreen(this, false)));
        button("Tutup", this::close);
    }

    private void toggle(String label, BooleanSupplier state, Runnable flip) {
        button(label + ": " + (state.getAsBoolean() ? "ON" : "OFF"), () -> {
            flip.run();
            clearAndInit();
        });
    }

    private void button(String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(width / 2 - 100, 28 + row++ * 23, 200, 20).build());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
