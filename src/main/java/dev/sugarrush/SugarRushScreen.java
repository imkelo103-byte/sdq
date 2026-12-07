package dev.sugarrush;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

public class SugarRushScreen extends Screen {
    static final Identifier CAR = Identifier.of("sugarrush", "textures/gui/car.png");
    static final int RED = 0xFFE3111F, CANDY = 0xFFFF4757, SNOW = 0xFFFFFFFF, DEEP = 0xFF5C0610, BLUSH = 0xFFFFE1E4;

    record Cat(String name, String[] mods) {}

    static final Cat[] CATS = {
        new Cat("Settings", new String[]{"Theme colors", "Keybinds", "Config folder", "Auto save", "Notifications", "Sound effects"}),
        new Cat("HUD", new String[]{"Watermark", "Module list", "Coordinates", "FPS counter", "Armor status", "Potion effects", "Session timer"}),
        new Cat("Combat", new String[]{"Kill aura", "Reach", "Velocity", "Auto totem", "Crystal aura", "Trigger bot"}),
        new Cat("Visuals", new String[]{"Fullbright", "Zoom", "Nametags", "Chams", "Trajectories", "No overlay", "Custom sky"}),
        new Cat("Base finding", new String[]{"SusChunks", "ChunkFinder", "Amethyst Bypass", "Chunk Scanner", "Suspicious ESP", "Tunnel Hole ESP",
            "Bedrock Void ESP", "Light Finder", "Seed Chunk Finder", "Spawner Beam", "Player ESP", "Player Xray", "Block ESP", "Storage ESP",
            "Block Notifier", "Tracers", "Light Debug", "Home Meta", "Render Distance Toggle", "BlockEntity ESP", "Motion Scanner", "Activity Inspector"}),
        new Cat("Donut", new String[]{"Spawner finder", "Auction helper", "Shard tracker", "Money tracker", "Auto sell", "Rank display"}),
        new Cat("AC off", null),
        new Cat("Client", new String[]{"Auto update", "Discord presence", "Chat prefix", "Capes", "Friends list"}),
    };

    // Module on/off state. These are only flags: hook your real modules to this set.
    static final Set<String> ON = new HashSet<>(Set.of("SusChunks", "Block ESP", "Storage ESP", "Watermark"));
    static int selected = 4;
    static boolean acToggled = false;

    private int cx, cy, ringR;

    public SugarRushScreen() {
        super(Text.literal("Sugar Rush"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        cx = width / 2 - 90;
        cy = height / 2;
        ringR = (int) (Math.min(height * 0.36, width * 0.30));
        int nodeR = Math.max(18, (int) (ringR * 0.30));

        for (int i = 0; i < CATS.length; i++) {
            double a = Math.toRadians(-112.5 + 45 * i);
            int nx = cx + (int) Math.round(Math.cos(a) * ringR);
            int ny = cy + (int) Math.round(Math.sin(a) * ringR);
            final int idx = i;
            addDrawableChild(new Node(idx, nx, ny, nodeR, () -> pick(idx)));
        }

        if (selected >= 0 && CATS[selected].mods() != null) {
            String[] mods = CATS[selected].mods();
            int rowH = Math.min(20, (height - 60) / mods.length);
            int px = Math.min(width - 176, cx + ringR + nodeR + 24);
            int py = Math.max(30, cy - (rowH * mods.length) / 2);
            for (int j = 0; j < mods.length; j++) {
                addDrawableChild(new Row(px, py + j * rowH, 160, rowH - 2, mods[j]));
            }
        }
    }

    private void pick(int i) {
        if (CATS[i].mods() == null) {
            acToggled = !acToggled;
            return;
        }
        selected = (selected == i) ? -1 : i;
        clearAndInit();
    }

    // ---- drawing helpers (filled circles from scanlines) ----
    static void disc(DrawContext ctx, int x, int y, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
            ctx.fill(x - half, y + dy, x + half, y + dy + 1, color);
        }
    }

    static void cloud(DrawContext ctx, int x, int y, int r, int color) {
        int body = (int) (r * 0.72), bump = (int) (r * 0.28);
        disc(ctx, x, y, body, color);
        for (int i = 0; i < 10; i++) {
            double a = i / 10.0 * Math.PI * 2;
            disc(ctx, x + (int) Math.round(Math.cos(a) * body), y + (int) Math.round(Math.sin(a) * body), bump, color);
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Clear glass look: only a light red tint, no blur.
        ctx.fill(0, 0, width, height, 0x38600010);

        // Candy-cane ring
        for (int k = 0; k < 96; k++) {
            double a = k / 96.0 * Math.PI * 2;
            int px = cx + (int) Math.round(Math.cos(a) * ringR);
            int py = cy + (int) Math.round(Math.sin(a) * ringR);
            ctx.fill(px - 2, py - 2, px + 2, py + 2, k % 2 == 0 ? RED : SNOW);
        }

        // Center cloud with the race car
        int cr = (int) (ringR * 0.56);
        cloud(ctx, cx, cy, cr, SNOW);
        disc(ctx, cx, cy, (int) (cr * 0.78), RED);
        disc(ctx, cx, cy, (int) (cr * 0.74), DEEP);
        int w = (int) (cr * 1.05), h = w * 228 / 360;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, CAR, cx - w / 2, cy - h / 2, 0f, 0f, w, h, 360, 228, 360, 228);

        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Sugar Rush").formatted(Formatting.BOLD, Formatting.RED), width / 2, 10, SNOW);
    }

    // ---- category node ----
    class Node extends ButtonWidget {
        final int idx, ncx, ncy, r;

        Node(int idx, int ncx, int ncy, int r, Runnable action) {
            super(ncx - r, ncy - r, r * 2, r * 2, net.minecraft.text.Text.literal(CATS[idx].name()), b -> action.run(), DEFAULT_NARRATION_SUPPLIER);
            this.idx = idx; this.ncx = ncx; this.ncy = ncy; this.r = r;
            this.setAlpha(0f);
        }

        @Override
        public void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean sel = idx == selected;
            int rr = isHovered() ? r + 2 : r;
            cloud(ctx, ncx, ncy, rr, idx % 2 == 0 ? CANDY : SNOW);
            disc(ctx, ncx, ncy, (int) (rr * 0.62), SNOW);
            disc(ctx, ncx, ncy, (int) (rr * 0.58), sel ? BLUSH : DEEP);
            String label = CATS[idx].mods() == null ? (acToggled ? "AC on" : "AC off") : CATS[idx].name();
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.drawCenteredTextWithShadow(tr, label, ncx, ncy - 4, sel ? RED : SNOW);
        }
    }

    // ---- module row ----
    class Row extends ButtonWidget {
        final String mod;

        Row(int x, int y, int w, int h, String mod) {
            super(x, y, w, h, net.minecraft.text.Text.literal(mod), b -> {
                if (!ON.remove(mod)) ON.add(mod);
            }, DEFAULT_NARRATION_SUPPLIER);
            this.mod = mod;
            this.setAlpha(0f);
        }

        @Override
        public void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean on = ON.contains(mod);
            int bg = on ? RED : (isHovered() ? 0x90FFFFFF : 0x90400008);
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.drawTextWithShadow(tr, mod, getX() + 6, getY() + (getHeight() - 8) / 2, SNOW);
            int px = getX() + getWidth() - 20, py = getY() + (getHeight() - 8) / 2;
            ctx.fill(px, py, px + 14, py + 8, on ? SNOW : 0x60FFFFFF);
            ctx.fill(on ? px + 8 : px + 1, py + 1, on ? px + 13 : px + 6, py + 7, on ? RED : SNOW);
        }
    }
}
