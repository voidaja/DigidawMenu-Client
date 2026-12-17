package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Digidaw Series main menu.
 * The live player model and skin are rendered on the left. The right panel
 * uses a blue pixel-style treatment and reads level information from the
 * server player-list display name when the server plugin provides it.
 */
public final class DigidawMenuScreen extends Screen {
    private String page = "MAIN";
    private int openTicks = 0;
    private int panelX, panelY, panelW, buttonH, gap;
    private int profileY, dailyY, passY, milestoneY, bottomY;

    private static final Pattern LEVEL_PATTERN =
            Pattern.compile("(?i)\\bLv\\.?\\s*(\\d+)");
    private static final Pattern RANK_PATTERN =
            Pattern.compile("\\[([^\\]]+)\\]");

    public DigidawMenuScreen() {
        super(Component.literal("DIGIDAW SERIES"));
    }

    @Override
    protected void init() {
        openTicks = 0;
        clearWidgets();
        if (!"MAIN".equals(page)) {
            addRenderableWidget(Button.builder(Component.empty(), b -> {
                page = "MAIN";
                rebuildWidgets();
            }).bounds(width - 210, height - 62, 170, 34).build());
            return;
        }

        panelW = Math.min(520, Math.max(330, width * 34 / 100));
        panelX = width - panelW - Math.max(28, width / 40);
        // Keep the identity card near the top edge, like the supplied reference.\n        panelY = 24;
        buttonH = Math.max(54, Math.min(78, height / 10));
        gap = Math.max(10, buttonH / 5);

        profileY = panelY + 88;
        dailyY = profileY + buttonH + gap;
        passY = dailyY + buttonH + gap;
        milestoneY = passY + buttonH + gap;
        bottomY = milestoneY + buttonH + gap;

        addButton("PROFILE", panelX, profileY, panelW, buttonH, "PROFILE");
        addButton("DAILY QUEST", panelX, dailyY, panelW, buttonH, "DAILY QUEST");
        addButton("LEVEL PASS", panelX, passY, panelW, buttonH, "LEVEL PASS");
        addButton("MILESTONE", panelX, milestoneY, panelW, buttonH, "MILESTONE");
        addButton("RANKING", panelX, bottomY, panelW / 2 - 5, buttonH - 8, "RANKING");
        addButton("MAIL", panelX + panelW / 2 + 5, bottomY, panelW / 2 - 5, buttonH - 8, "MAIL");
    }

    private void addButton(String label, int x, int y, int w, int h, String target) {
        addRenderableWidget(Button.builder(Component.empty(), b -> {
            page = target;
            rebuildWidgets();
        }).bounds(x, y, w, h).build());
    }

    private String serverIdentity(Minecraft minecraft) {
        try {
            Object connection = minecraft.getConnection();
            if (connection == null || minecraft.player == null) return "";
            Method getInfo = connection.getClass().getMethod("getPlayerInfo",
                    java.util.UUID.class);
            Object info = getInfo.invoke(connection, minecraft.player.getUUID());
            if (info == null) return "";
            Method getName = info.getClass().getMethod("getTabListDisplayName");
            Object component = getName.invoke(info);
            if (component == null) return "";
            return (String) component.getClass().getMethod("getString").invoke(component);
        } catch (ReflectiveOperationException ignored) {
            return "";
        }
    }

    private void drawPixelButton(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                 String label, String icon, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        // Draw the pixel-art button directly with GUI primitives. This avoids a
        // missing texture (the magenta/black checkerboard) on different clients.
        int edge = hover ? 0xFF8BEFFF : 0xFF39BFFF;
        int face = hover ? 0xFF1688E8 : 0xFF075CB8;
        g.fill(x, y, x + w, y + h, 0xFF03142D);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, edge);
        g.fill(x + 5, y + 5, x + w - 5, y + h - 5, 0xFF06336F);
        g.fill(x + 8, y + 8, x + w - 8, y + h - 8, face);
        // Dark lower bevel and bright upper bevel give the panel depth.
        g.fill(x + 8, y + 8, x + w - 8, y + 11, 0x885FE5FF);
        g.fill(x + 8, y + h - 11, x + w - 8, y + h - 8, 0xAA031C48);
        // Stepped diagonal highlights on the icon side, in the same blue palette.
        int band = Math.max(5, w / 18);
        for (int i = 0; i < 5; i++) {
            int bx = x + w / 3 - band + i * (band / 2 + 2);
            int by = y + 7 + i * 3;
            g.fill(bx, by, bx + band, y + h - 7 - i * 3, 0x443EC9FF);
        }
        // Small square pixel accents in opposite corners.
        g.fill(x + 10, y + 10, x + 16, y + 16, 0xFF8DEBFF);
        g.fill(x + w - 16, y + h - 16, x + w - 10, y + h - 10, 0xFF8DEBFF);
        g.fill(x + 7, y + 7, x + 11, y + 11, 0xFFFFFFFF);
        g.fill(x + w - 11, y + h - 11, x + w - 7, y + h - 7, 0xFFFFFFFF);
        g.centeredText(font, icon, x + w / 6, y + h / 2 - 9, 0xFFBDEFFF);
        g.centeredText(font, label, x + (w * 3 / 5), y + h / 2 - 5, 0xFFF1FAFF);
    }

    @Override
    public void tick() {
        super.tick();
        if (openTicks < 8) openTicks++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // Background first so it never dims the interactive buttons.
        g.fill(0, 0, width, height, 0xE9081423);
        g.fill(0, 0, width, height, 0x331E75B9);
        g.fill(14, 14, width - 14, 18, 0xFF20D8E5);
        g.fill(14, height - 18, width - 14, height - 14, 0xFF20D8E5);
        g.fill(14, 14, 18, height - 14, 0xFF20D8E5);
        g.fill(width - 18, 14, width - 14, height - 14, 0xFF20D8E5);

        Minecraft minecraft = Minecraft.getInstance();
        if ("MAIN".equals(page)) {
            int stageRight = panelX - 26;
            g.fill(28, 28, stageRight, height - 28, 0x33102035);
            g.fill(42, 42, stageRight - 12, 45, 0x8835DDEB);

            if (minecraft.player != null) {
                int left = 42;
                int right = Math.max(left + 100, stageRight - 10);
                int top = 42;
                int bottom = height - 36;
                int size = Math.min(300, Math.max(120, (bottom - top) / 2));
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                        g, left, top, right, bottom, size, 0.0F,
                        (float) mouseX, (float) mouseY, minecraft.player
                );
            }
        }

        super.extractRenderState(g, mouseX, mouseY, delta);

        if ("MAIN".equals(page)) {
            String playerName = minecraft.getUser().getName();
            String identity = serverIdentity(minecraft);
            Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
            Matcher rankMatcher = RANK_PATTERN.matcher(identity);
            String levelText = levelMatcher.find() ? "Lv." + levelMatcher.group(1) : "LEVEL --";
            String rankText = rankMatcher.find() ? rankMatcher.group(1) : "DIGIDAW SERIES";

            int headerH = 66;
            int slide = Math.max(0, 28 - openTicks * 4);
            int hx = panelX + slide;
            g.fill(hx - 2, panelY - 2, hx + panelW + 2,
                    panelY + headerH + 2, 0xFF06172F);
            g.fill(hx, panelY, hx + panelW, panelY + headerH, 0xFF0755A5);
            g.fill(hx + 4, panelY + 4, hx + panelW - 4,
                    panelY + headerH - 4, 0xFF0A2444);
            // Use the active Minecraft PlayerSkin. SkinRestorer's texture is already
            // delivered in this profile, so head and 3D body stay in sync.
            g.fill(hx + 9, panelY + 8, hx + 59, panelY + 58, 0xFF32BFFF);
            g.fill(hx + 13, panelY + 12, hx + 55, panelY + 54, 0xFF0B315C);
            if (minecraft.player != null) {
                PlayerFaceExtractor.extractRenderState(g, minecraft.player.getSkin(),
                        hx + 14, panelY + 13, 40);
            }
            g.text(font, playerName, hx + 72, panelY + 13, 0xFFFFFFFF, true);
            g.text(font, levelText + "  [" + rankText + "]",
                    hx + 72, panelY + 37, 0xFF62B8FF, true);

            drawPixelButton(g, panelX + slide, profileY, panelW, buttonH,
                    "PROFILE", "P", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, dailyY, panelW, buttonH,
                    "DAILY QUEST", "✓", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, passY, panelW, buttonH,
                    "LEVEL PASS", "★", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, milestoneY, panelW, buttonH,
                    "MILESTONE", "🏆", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, bottomY, panelW / 2 - 5, buttonH - 8,
                    "RANKING", "♛", mouseX, mouseY);
            drawPixelButton(g, panelX + panelW / 2 + 5 + slide, bottomY,
                    panelW / 2 - 5, buttonH - 8, "MAIL", "✉", mouseX, mouseY);

        } else {
            g.centeredText(font, page, width / 2, height / 2 - 30, 0xFFFFFFFF);
            g.centeredText(font, "Halaman ini akan terhubung ke sistem plugin server.",
                    width / 2, height / 2, 0xFF9DEDEA);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
