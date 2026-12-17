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
        // Keep the identity card near the top edge, like the supplied reference.
        panelY = 24;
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
        int edge = hover ? 0xFF9CEEFF : 0xFF42C9FF;
        int face = hover ? 0xFF1689E8 : 0xFF0869C5;
        g.fill(x + 3, y + 4, x + w + 3, y + h + 4, 0xCC020A1B);
        g.fill(x, y, x + w, y + h, 0xFF03142D);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, edge);
        g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFF06336F);
        g.fill(x + 9, y + 9, x + w - 9, y + h - 9, face);
        int band = Math.max(5, w / 18);
        for (int i = 0; i < 4; i++) {
            int bx = x + w / 3 - band + i * (band / 2 + 2);
            int by = y + 8 + i * 3;
            g.fill(bx, by, bx + band, y + h - 8 - i * 3, 0x443ED4FF);
        }
        g.fill(x + 10, y + 10, x + 17, y + 17, 0xFF9CEEFF);
        g.fill(x + w - 17, y + h - 17, x + w - 10, y + h - 10, 0xFF9CEEFF);
        g.fill(x + 8, y + 8, x + 12, y + 12, 0xFFFFFFFF);
        g.fill(x + w - 12, y + h - 12, x + w - 8, y + h - 8, 0xFFFFFFFF);
        int ix = x + Math.max(15, w / 6 - 19);
        int iy = y + h / 2 - 19;
        drawMenuIcon(g, icon, ix, iy);
        g.centeredText(font, label, x + (w * 3 / 5), y + h / 2 - 5, 0xFFF1FAFF);
    }

    private void drawMenuIcon(GuiGraphicsExtractor g, String kind, int x, int y) {
        int c = 0xFFBDEFFF;
        switch (kind) {
            case "profile" -> {
                g.fill(x + 13, y + 2, x + 27, y + 16, c);
                g.fill(x + 8, y + 18, x + 32, y + 35, c);
            }
            case "daily" -> {
                g.fill(x + 5, y + 16, x + 12, y + 23, c);
                g.fill(x + 12, y + 23, x + 19, y + 30, c);
                g.fill(x + 19, y + 16, x + 34, y + 30, c);
                g.fill(x + 25, y + 8, x + 32, y + 16, c);
            }
            case "pass" -> {
                g.fill(x + 7, y + 5, x + 32, y + 30, c);
                g.fill(x + 12, y + 10, x + 27, y + 25, 0xFF07509C);
                g.fill(x + 17, y + 11, x + 22, y + 24, c);
                g.fill(x + 12, y + 16, x + 27, y + 21, c);
            }
            case "milestone" -> {
                g.fill(x + 10, y + 4, x + 28, y + 24, c);
                g.fill(x + 5, y + 7, x + 11, y + 21, c);
                g.fill(x + 27, y + 7, x + 33, y + 21, c);
                g.fill(x + 14, y + 24, x + 24, y + 29, c);
                g.fill(x + 11, y + 29, x + 27, y + 34, c);
            }
            case "ranking" -> {
                g.fill(x + 4, y + 22, x + 12, y + 34, c);
                g.fill(x + 15, y + 14, x + 23, y + 34, c);
                g.fill(x + 26, y + 6, x + 34, y + 34, c);
                g.fill(x + 3, y + 34, x + 36, y + 38, 0xFF63C9FF);
            }
            case "mail" -> {
                g.fill(x + 3, y + 9, x + 35, y + 31, c);
                g.fill(x + 7, y + 13, x + 31, y + 27, 0xFF0A4E98);
                g.fill(x + 5, y + 11, x + 19, y + 22, 0xFF8BDFFF);
                g.fill(x + 19, y + 22, x + 33, y + 11, 0xFF8BDFFF);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (openTicks < 8) openTicks++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // Background first so it never dims the interactive buttons.
        g.fill(0, 0, width, height, 0xFF071426);
        g.fill(0, 0, width, height, 0x33206CA8);
        for (int gx = 24; gx < width; gx += 32) {
            g.fill(gx, 20, gx + 1, height - 20, 0x1237A7D8);
        }
        for (int gy = 24; gy < height; gy += 32) {
            g.fill(20, gy, width - 20, gy + 1, 0x102D9CCB);
        }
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
                    "PROFILE", "profile", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, dailyY, panelW, buttonH,
                    "DAILY QUEST", "daily", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, passY, panelW, buttonH,
                    "LEVEL PASS", "pass", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, milestoneY, panelW, buttonH,
                    "MILESTONE", "milestone", mouseX, mouseY);
            drawPixelButton(g, panelX + slide, bottomY, panelW / 2 - 5, buttonH - 8,
                    "RANKING", "ranking", mouseX, mouseY);
            drawPixelButton(g, panelX + panelW / 2 + 5 + slide, bottomY,
                    panelW / 2 - 5, buttonH - 8, "MAIL", "mail", mouseX, mouseY);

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
