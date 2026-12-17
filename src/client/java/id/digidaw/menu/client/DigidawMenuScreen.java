
package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DigidawMenuScreen extends Screen {

    private String page = "MAIN";

    public DigidawMenuScreen() {
        super(Component.literal("DigidawMenu"));
    }

    @Override
    protected void init() {
        if (!"MAIN".equals(page)) {
            addRenderableWidget(Button.builder(
                    Component.literal("BACK"),
                    b -> {
                        page = "MAIN";
                        rebuildWidgets();
                    }
            ).bounds(width / 2 - 55, height - 48, 110, 24).build());
            return;
        }

        int panelW = Math.min(330, width / 2 - 24);
        int x = width - panelW - 34;
        int y = Math.max(42, height / 2 - 132);

        addRenderableWidget(button("PROFILE", x, y, panelW, 38, "PROFILE"));

        addRenderableWidget(button(
                "DAILY QUEST", x, y + 48,
                panelW / 2 - 5, 64, "DAILY QUEST"
        ));

        addRenderableWidget(button(
                "LEVEL PASS", x + panelW / 2 + 5, y + 48,
                panelW / 2 - 5, 64, "LEVEL PASS"
        ));

        addRenderableWidget(button(
                "MILESTONE", x, y + 122,
                panelW, 48, "MILESTONE"
        ));

        addRenderableWidget(button(
                "RANKING", x + panelW - 148, y + 180,
                68, 34, "RANKING"
        ));

        addRenderableWidget(button(
                "MAIL", x + panelW - 72, y + 180,
                68, 34, "MAIL"
        ));
    }

    private Button button(
            String label,
            int x,
            int y,
            int w,
            int h,
            String target
    ) {
        return Button.builder(Component.literal(label), b -> {
            page = target;
            rebuildWidgets();
        }).bounds(x, y, w, h).build();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor g,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(g, mouseX, mouseY, delta);

        g.fill(0, 0, width, height, 0xD9081420);

        int edge = 0xFF35E6E1;

        g.fill(12, 12, width - 12, 15, edge);
        g.fill(12, height - 15, width - 12, height - 12, edge);
        g.fill(12, 12, 15, height - 12, edge);
        g.fill(width - 15, 12, width - 12, height - 12, edge);

        if ("MAIN".equals(page)) {
            int cx = width / 4;
            int cy = height / 2;

            // Character placeholder
            g.fill(cx - 62, cy - 120, cx + 62, cy + 10, 0xFF202B36);
            g.fill(cx - 48, cy - 175, cx + 48, cy - 78, 0xFF14CFCB);

            g.fill(cx - 28, cy - 143, cx - 8, cy - 120, 0xFF111923);
            g.fill(cx + 8, cy - 143, cx + 28, cy - 120, 0xFF111923);

            g.fill(cx - 92, cy + 10, cx + 92, cy + 170, 0xFF18232D);
            g.fill(cx - 74, cy + 112, cx + 74, cy + 190, 0xFF13BDBA);

            g.centeredText(
                    font,
                    "PLAYER",
                    cx,
                    Math.min(height - 28, cy + 205),
                    0xFFFFFFFF
            );

            g.text(
                    font,
                    Minecraft.getInstance().getUser().getName(),
                    width - 340,
                    28,
                    0xFFFFFFFF,
                    true
            );

            g.text(
                    font,
                    "PROFILE  •  DAILY QUEST  •  LEVEL PASS  •  MILESTONE",
                    width - 340,
                    44,
                    0xFF38E7E0,
                    true
            );

        } else {
            g.centeredText(
                    font,
                    page,
                    width / 2,
                    height / 2 - 30,
                    0xFFFFFFFF
            );

            g.centeredText(
                    font,
                    "Konten halaman ini akan dihubungkan ke data server.",
                    width / 2,
                    height / 2,
                    0xFF9DEDEA
            );
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
