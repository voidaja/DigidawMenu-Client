package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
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
        panelY = Math.max(92, height / 2 - 205);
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
        int edge = hover ? 0xFFB8F5FF : 0xFF35BFFF;
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF06172F);
        g.fill(x, y, x + w, y + h, edge);
        g.fill(x + 4, y + 4, x + w - 4, y + h - 4, 0xFF0755A5);
        g.fill(x + 7, y + 7, x + w - 7, y + h - 7, 0xFF0878D8);
        // Diagonal highlight bands create a layered, game-button appearance.
        int bandW = Math.max(18, w / 9);
        g.fill(x + w / 3, y + 5, x + w / 3 + bandW, y + h - 5, 0x5539B9FF);
        g.fill(x + w / 3 + bandW + 7, y + 5,
                x + w / 3 + bandW + 12, y + h - 5, 0x4439B9FF);
        g.fill(x + 10, y + 10, x + 17, y + 17, 0xFF65D8FF);
        g.fill(x + w - 18, y + h - 17, x + w - 10, y + h - 10, 0xFF65D8FF);

        int iconX = x + Math.max(18, w / 12);
        int iconY = y + h / 2;
        g.centeredText(font, icon, iconX + 30, iconY - 9, 0xFFBDEFFF);
        g.text(font, label, x + w / 2, y + h / 2 - 5, 0xFFF1FAFF, true);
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
            g.fill(panelX - 2, panelY - 2, panelX + panelW + 2,
                    panelY + headerH + 2, 0xFF06172F);
            g.fill(panelX, panelY, panelX + panelW, panelY + headerH, 0xFF0755A5);
            g.fill(panelX + 4, panelY + 4, panelX + panelW - 4,
                    panelY + headerH - 4, 0xFF0A2444);
            // Avatar frame; the actual 3D skin is displayed prominently on the left.
            g.fill(panelX + 10, panelY + 9, panelX + 58, panelY + 57, 0xFF32BFFF);
            g.fill(panelX + 14, panelY + 13, panelX + 54, panelY + 53, 0xFF0B315C);
            g.centeredText(font, playerName.substring(0, 1).toUpperCase(),
                    panelX + 34, panelY + 24, 0xFFFFFFFF);
            g.text(font, playerName, panelX + 72, panelY + 13, 0xFFFFFFFF, true);
            g.text(font, levelText + "  [" + rankText + "]",
                    panelX + 72, panelY + 37, 0xFF62B8FF, true);

            drawPixelButton(g, panelX, profileY, panelW, buttonH,
                    "PROFILE", "P", mouseX, mouseY);
            drawPixelButton(g, panelX, dailyY, panelW, buttonH,
                    "DAILY QUEST", "✓", mouseX, mouseY);
            drawPixelButton(g, panelX, passY, panelW, buttonH,
                    "LEVEL PASS", "★", mouseX, mouseY);
            drawPixelButton(g, panelX, milestoneY, panelW, buttonH,
                    "MILESTONE", "🏆", mouseX, mouseY);
            drawPixelButton(g, panelX, bottomY, panelW / 2 - 5, buttonH - 8,
                    "RANKING", "♛", mouseX, mouseY);
            drawPixelButton(g, panelX + panelW / 2 + 5, bottomY,
                    panelW / 2 - 5, buttonH - 8, "MAIL", "✉", mouseX, mouseY);

            g.text(font, "DIGIDAW SERIES  •  PROFILE  •  QUESTS  •  PROGRESSION",
                    38, height - 31, 0xFF9DEDEA, true);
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
