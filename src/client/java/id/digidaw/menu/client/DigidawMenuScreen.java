package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Digidaw Series client menu. */
public final class DigidawMenuScreen extends Screen {
    private String page = "MAIN";
    private int openTicks;
    private static final Identifier BUTTON_TEXTURE = Identifier.fromNamespaceAndPath(
            "digidawmenu", "textures/gui/blue_button.png");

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
            addRenderableWidget(Button.builder(Component.literal("BACK"), b -> {
                page = "MAIN";
                rebuildWidgets();
            }).bounds(width - 190, height - 58, 150, 30).build());
            return;
        }

        panelW = Math.min(500, Math.max(300, width * 34 / 100));
        panelX = width - panelW - Math.max(24, width / 40);
        panelY = Math.max(34, height / 2 - 218);
        buttonH = Math.max(48, Math.min(72, height / 10));
        gap = Math.max(8, buttonH / 6);

        // The identity card sits above the menu buttons, matching the reference.
        profileY = panelY + 78;
        dailyY = profileY + buttonH + gap;
        passY = dailyY + buttonH + gap;
        milestoneY = passY + buttonH + gap;
        bottomY = milestoneY + buttonH + gap;

        addButton(panelX, profileY, panelW, buttonH, "PROFILE");
        addButton(panelX, dailyY, panelW, buttonH, "DAILY QUEST");
        addButton(panelX, passY, panelW, buttonH, "LEVEL PASS");
        addButton(panelX, milestoneY, panelW, buttonH, "MILESTONE");
        addButton(panelX, bottomY, panelW / 2 - 5, buttonH - 8, "RANKING");
        addButton(panelX + panelW / 2 + 5, bottomY, panelW / 2 - 5,
                buttonH - 8, "MAIL");
    }

    private void addButton(int x, int y, int w, int h, String target) {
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

    private void drawButton(GuiGraphicsExtractor g, int x, int y, int w, int h,
                            String label, String icon, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w
                && mouseY >= y && mouseY <= y + h;
        // Stretch the existing blue texture; never draw magenta/black debug fills.
        g.blit(BUTTON_TEXTURE, x, y, x + w, y + h,
                0.0F, 1.0F, 0.0F, 1.0F);
        if (hover) g.fill(x + 5, y + 4, x + w - 5, y + 7, 0x55D7F7FF);
        g.centeredText(font, icon, x + w / 6, y + h / 2 - 8, 0xFFBDEFFF);
        g.centeredText(font, label, x + (w * 3 / 5), y + h / 2 - 5,
                0xFFF1FAFF);
    }

    @Override
    public void tick() {
        super.tick();
        if (openTicks < 8) openTicks++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX,
                                   int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xE9081423);
        g.fill(0, 0, width, height, 0x331E75B9);
        g.fill(14, 14, width - 14, 18, 0xFF20D8E5);
        g.fill(14, height - 18, width - 14, height - 14, 0xFF20D8E5);
        g.fill(14, 14, 18, height - 14, 0xFF20D8E5);
        g.fill(width - 18, 14, width - 14, height - 14, 0xFF20D8E5);

        Minecraft minecraft = Minecraft.getInstance();
        if ("MAIN".equals(page)) {
            int stageRight = panelX - 24;
            g.fill(28, 28, stageRight, height - 28, 0x33102035);
            g.fill(42, 42, stageRight - 12, 45, 0x8835DDEB);
            if (minecraft.player != null) {
                int left = 42, right = Math.max(left + 100, stageRight - 10);
                int top = 42, bottom = height - 36;
                int size = Math.min(300, Math.max(120, (bottom - top) / 2));
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                        g, left, top, right, bottom, size, 0.0F,
                        (float) mouseX, (float) mouseY, minecraft.player);
            }
        }

        super.extractRenderState(g, mouseX, mouseY, delta);

        if ("MAIN".equals(page)) {
            String playerName = minecraft.getUser().getName();
            String identity = serverIdentity(minecraft);
            Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
            Matcher rankMatcher = RANK_PATTERN.matcher(identity);
            String levelText = levelMatcher.find()
                    ? "Lv." + levelMatcher.group(1) : "LEVEL --";
            String rankText = rankMatcher.find()
                    ? rankMatcher.group(1) : "DIGIDAW SERIES";

            int slide = Math.max(0, 22 - openTicks * 3);
            int hx = panelX + slide;
            int headerH = 64;
            // Combined nickname / avatar / level card.
            g.fill(hx - 2, panelY - 2, hx + panelW + 2,
                    panelY + headerH + 2, 0xFF06172F);
            g.fill(hx, panelY, hx + panelW, panelY + headerH, 0xFF0755A5);
            g.fill(hx + 4, panelY + 4, hx + panelW - 4,
                    panelY + headerH - 4, 0xFF0A2444);
            g.fill(hx + 9, panelY + 7, hx + 61, panelY + 59, 0xFF32BFFF);
            g.fill(hx + 13, panelY + 11, hx + 57, panelY + 55, 0xFF0B315C);
            // Uses the active client PlayerSkin, which is the skin supplied by
            // the server via SkinRestorer when that skin is sent to this client.
            if (minecraft.player != null) {
                PlayerFaceExtractor.extractRenderState(g, minecraft.player.getSkin(),
                        hx + 14, panelY + 12, 42);
            }
            g.text(font, playerName, hx + 72, panelY + 12, 0xFFFFFFFF, true);
            g.text(font, levelText + "  [" + rankText + "]",
                    hx + 72, panelY + 36, 0xFF62B8FF, true);

            drawButton(g, panelX + slide, profileY, panelW, buttonH,
                    "PROFILE", "♟", mouseX, mouseY);
            drawButton(g, panelX + slide, dailyY, panelW, buttonH,
                    "DAILY QUEST", "✓", mouseX, mouseY);
            drawButton(g, panelX + slide, passY, panelW, buttonH,
                    "LEVEL PASS", "★", mouseX, mouseY);
            drawButton(g, panelX + slide, milestoneY, panelW, buttonH,
                    "MILESTONE", "♜", mouseX, mouseY);
            drawButton(g, panelX + slide, bottomY, panelW / 2 - 5,
                    buttonH - 8, "RANKING", "♛", mouseX, mouseY);
            drawButton(g, panelX + panelW / 2 + 5 + slide, bottomY,
                    panelW / 2 - 5, buttonH - 8, "MAIL", "✉", mouseX, mouseY);
        } else {
            g.centeredText(font, page, width / 2, height / 2 - 30, 0xFFFFFFFF);
            g.centeredText(font,
                    "Halaman ini akan terhubung ke sistem plugin server.",
                    width / 2, height / 2, 0xFF9DEDEA);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
