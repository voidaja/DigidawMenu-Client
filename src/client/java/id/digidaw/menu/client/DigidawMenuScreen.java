package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/**
 * Full-screen DigidawMenu for Minecraft 26.3.
 * The player's live entity is rendered on the left; the vanilla inventory
 * renderer provides the same mouse-following 3D rotation used by inventory UI.
 */
public final class DigidawMenuScreen extends Screen {
    private String page = "MAIN";

    public DigidawMenuScreen() {
        super(Component.literal("DigidawMenu"));
    }

    @Override
    protected void init() {
        if (!"MAIN".equals(page)) {
            addRenderableWidget(Button.builder(Component.literal("BACK"), b -> {
                page = "MAIN";
                rebuildWidgets();
            }).bounds(width - 286, height - 58, 240, 30).build());
            return;
        }

        int panelW = Math.min(330, Math.max(250, width / 3));
        int x = width - panelW - 42;
        int y = Math.max(82, height / 2 - 112);

        addRenderableWidget(button("PROFILE", x, y, panelW, 42, "PROFILE"));
        addRenderableWidget(button("DAILY QUEST", x, y + 54, panelW / 2 - 6, 62, "DAILY QUEST"));
        addRenderableWidget(button("LEVEL PASS", x + panelW / 2 + 6, y + 54,
                panelW / 2 - 6, 62, "LEVEL PASS"));
        addRenderableWidget(button("MILESTONE", x, y + 128, panelW, 48, "MILESTONE"));
        addRenderableWidget(button("RANKING", x, y + 190, panelW / 2 - 6, 36, "RANKING"));
        addRenderableWidget(button("MAIL", x + panelW / 2 + 6, y + 190,
                panelW / 2 - 6, 36, "MAIL"));
    }

    private Button button(String label, int x, int y, int w, int h, String target) {
        return Button.builder(Component.literal(label), b -> {
            page = target;
            rebuildWidgets();
        }).bounds(x, y, w, h).build();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);

        // Dark cinematic overlay and cyan frame.
        g.fill(0, 0, width, height, 0xD9081420);
        g.fill(12, 12, width - 12, 15, 0xFF35E6E1);
        g.fill(12, height - 15, width - 12, height - 12, 0xFF35E6E1);
        g.fill(12, 12, 15, height - 12, 0xFF35E6E1);
        g.fill(width - 15, 12, width - 12, height - 12, 0xFF35E6E1);

        Minecraft minecraft = Minecraft.getInstance();
        if ("MAIN".equals(page)) {
            // Left player stage.
            int stageRight = width - Math.min(390, width / 3) - 34;
            g.fill(28, 28, stageRight, height - 28, 0x55101F2B);
            g.fill(36, 36, stageRight - 8, 39, 0xAA35E6E1);

            if (minecraft.player != null) {
                int left = 48;
                int right = Math.max(left + 100, stageRight - 12);
                int top = 42;
                int bottom = height - 38;
                int size = Math.min(250, Math.max(120, (bottom - top) / 2));
                // This renders the actual client player and skin, not a placeholder.
                // Mouse movement controls the model's facing direction.
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                        g, left, top, right, bottom, size, 0.0F,
                        (float) mouseX, (float) mouseY, minecraft.player
                );
            }

            g.text(font, minecraft.getUser().getName(), width - 354, 30, 0xFFFFFFFF, true);
            g.text(font, "DIGIDAW NETWORK", width - 354, 47, 0xFF38E7E0, true);
            g.text(font, "PROFILE  •  QUESTS  •  PROGRESSION",
                    48, height - 25, 0xFF9DEDEA, true);
        } else {
            g.centeredText(font, page, width / 2, height / 2 - 30, 0xFFFFFFFF);
            g.centeredText(font, "Konten halaman ini akan dihubungkan ke data server.",
                    width / 2, height / 2, 0xFF9DEDEA);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
