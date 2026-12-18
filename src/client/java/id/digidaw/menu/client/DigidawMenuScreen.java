package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Digidaw Series client menu with supplied blue pixel-art textures. */
public final class DigidawMenuScreen extends Screen {
    private String page = "MAIN";
    private int openTicks;

    private static final Identifier PROFILE_TEXTURE = texture("profile_button");
    private static final Identifier NICKNAME_TEXTURE = texture("nickname_card");
    private static final Identifier DAILY_TEXTURE = texture("dailyquest_button");
    private static final Identifier PASS_TEXTURE = texture("levelpass_button");
    private static final Identifier MILESTONE_TEXTURE = texture("milestone_button");

    private int panelX, panelY, panelW, buttonH, gap;
    private int identityW, identityX, identityH, profileY, dailyY, passY, milestoneY, bottomY, smallButtonH;

    private static final Pattern LEVEL_PATTERN =
            Pattern.compile("(?i)\\bLv\\.?\\s*(\\d+)");
    private static final Pattern RANK_PATTERN =
            Pattern.compile("\\[([^\\]]+)\\]");

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(
                "digidawmenu", "textures/gui/" + name + ".png");
    }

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
        buttonH = Math.min(130, Math.max(72,
                Math.min(panelW * 28 / 100, (height - 190) / 6)));
        gap = Math.max(8, buttonH / 11);
        // Give the nickname card extra horizontal room while keeping its right edge aligned
        // with the menu buttons. This prevents the live avatar frame from being clipped.
        identityW = panelW + Math.max(28, panelW * 14 / 100);
        identityX = panelX - (identityW - panelW);
        identityH = Math.max(72, identityW * 33 / 141);
        smallButtonH = Math.max(48, buttonH * 3 / 5);

        int totalH = identityH + 14 + buttonH * 4 + gap * 4 + smallButtonH;
        panelY = Math.max(20, (height - totalH) / 2);
        profileY = panelY + identityH + 14;
        dailyY = profileY + buttonH + gap;
        passY = dailyY + buttonH + gap;
        milestoneY = passY + buttonH + gap;
        bottomY = milestoneY + buttonH + gap;

        addButton(panelX, profileY, panelW, buttonH, "PROFILE");
        addButton(panelX, dailyY, panelW, buttonH, "DAILY QUEST");
        addButton(panelX, passY, panelW, buttonH, "LEVEL PASS");
        addButton(panelX, milestoneY, panelW, buttonH, "MILESTONE");
        int rankingW = panelW * 72 / 100;
        addButton(panelX + (panelW - rankingW) / 2, bottomY,
                rankingW, smallButtonH, "RANKING");
    }

    private void addButton(int x, int y, int w, int h, String target) {
        Button hitbox = Button.builder(Component.empty(), b -> {
            page = target;
            rebuildWidgets();
        }).bounds(x, y, w, h).build();
        // The menu owns all visuals. Keep vanilla Button chrome invisible so
        // its background/border cannot show through transparent PNG pixels.
        hitbox.setAlpha(0.0F);
        addRenderableWidget(hitbox);
    }

    private void drawSmallActionButton(GuiGraphicsExtractor g, int x, int y,
                                       int w, int h, String label) {
        // Clean native blue controls until dedicated Ranking artwork exists.
        g.fill(x, y, x + w, y + h, 0xFF061B3B);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFF0756A5);
        g.fill(x + 5, y + 5, x + w - 5, y + 8, 0x6639C9FF);
        g.fill(x + 5, y + h - 8, x + w - 5, y + h - 5, 0xFF24BDF2);
        g.fill(x + 5, y + 5, x + 8, y + h - 5, 0xFF24BDF2);
        g.fill(x + w - 8, y + 5, x + w - 5, y + h - 5, 0xFF24BDF2);
        g.centeredText(font, label, x + w / 2, y + h / 2 - 4, 0xFFF1FAFF);
    }

    private String serverIdentity(Minecraft minecraft) {
        try {
            Object connection = minecraft.getConnection();
            if (connection == null || minecraft.player == null) return "";
            Method getInfo = connection.getClass().getMethod(
                    "getPlayerInfo", java.util.UUID.class);
            Object info = getInfo.invoke(connection, minecraft.player.getUUID());
            if (info == null) return "";
            Method getName = info.getClass().getMethod("getTabListDisplayName");
            Object component = getName.invoke(info);
            if (component == null) return "";
            return (String) component.getClass().getMethod("getString")
                    .invoke(component);
        } catch (ReflectiveOperationException ignored) {
            return "";
        }
    }

    private void drawTexture(GuiGraphicsExtractor g, Identifier texture,
                             int x, int y, int w, int h, int mouseX, int mouseY) {
        g.blit(texture, x, y, x + w, y + h,
                0.0F, 1.0F, 0.0F, 1.0F);
        boolean hover = mouseX >= x && mouseX <= x + w
                && mouseY >= y && mouseY <= y + h;
        if (hover) g.fill(x + 7, y + 5, x + w - 7, y + 8, 0x55D7F7FF);
    }

    private void drawIdentityCard(GuiGraphicsExtractor g, Minecraft minecraft,
                                  int x, int y, int cardW, int mouseX, int mouseY) {
        drawTexture(g, NICKNAME_TEXTURE, x, y, cardW, identityH, mouseX, mouseY);

        String playerName = minecraft.getUser().getName();
        String identity = serverIdentity(minecraft);
        Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
        Matcher rankMatcher = RANK_PATTERN.matcher(identity);
        String levelText = levelMatcher.find()
                ? "Lv." + levelMatcher.group(1) : "LEVEL --";
        String rankText = rankMatcher.find()
                ? rankMatcher.group(1) : "DIGIDAW SERIES";

        // Completely replace the sample portrait area baked into the card art.
        // Clearing the full tile (including its old frame) prevents a second
        // avatar border from showing behind the live player face.
        int avatarLeft = x + cardW * 3 / 100;
        int avatarRight = x + cardW * 25 / 100;
        int avatarTop = y + identityH * 7 / 100;
        int avatarBottom = y + identityH * 93 / 100;
        g.fill(avatarLeft, avatarTop, avatarRight, avatarBottom, 0xFF061B3B);
        g.fill(avatarLeft + 3, avatarTop + 3,
                avatarRight - 3, avatarBottom - 3, 0xFF0A2444);
        g.fill(avatarLeft + 3, avatarTop + 3,
                avatarRight - 3, avatarTop + 6, 0xFF24BDF2);
        g.fill(avatarLeft + 3, avatarBottom - 6,
                avatarRight - 3, avatarBottom - 3, 0xFF24BDF2);
        g.fill(avatarLeft + 3, avatarTop + 3,
                avatarLeft + 6, avatarBottom - 3, 0xFF24BDF2);
        g.fill(avatarRight - 6, avatarTop + 3,
                avatarRight - 3, avatarBottom - 3, 0xFF24BDF2);
        if (minecraft.player != null) {
            int faceSize = identityH * 62 / 100;
            int faceX = avatarLeft + (avatarRight - avatarLeft - faceSize) / 2;
            int faceY = avatarTop + (avatarBottom - avatarTop - faceSize) / 2;
            PlayerFaceExtractor.extractRenderState(g, minecraft.player.getSkin(),
                    faceX, faceY, faceSize);
        }

        g.fill(x + cardW * 26 / 100, y + identityH * 15 / 100,
                x + cardW * 91 / 100, y + identityH * 87 / 100, 0xFF09234A);
        g.text(font, playerName, x + cardW * 28 / 100,
                y + identityH * 25 / 100, 0xFFFFFFFF, true);
        g.text(font, levelText + "  [" + rankText + "]",
                x + cardW * 28 / 100, y + identityH * 57 / 100,
                0xFF62B8FF, true);
    }

    @Override
    public void tick() {
        super.tick();
        if (openTicks < 8) openTicks++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX,
                                   int mouseY, float delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if ("MAIN".equals(page)) {
            // Reserve a broad, unclipped preview area on the left. Keep the
            // complete player model comfortably inside the available height;
            // the smaller render scale leaves room for the helmet and held items.
            if (minecraft.player != null) {
                int left = 24;
                int right = Math.max(left + 120, panelX - 16);
                int top = 24;
                int bottom = height - 24;
                int previewHeight = Math.max(1, bottom - top);
                int size = Math.min(185, Math.max(110, previewHeight * 42 / 100));
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                        g, left, top, right, bottom, size, 0.0F,
                        (float) mouseX, (float) mouseY, minecraft.player);
            }
        }

        super.extractRenderState(g, mouseX, mouseY, delta);

        if ("MAIN".equals(page)) {
            int slide = Math.max(0, 18 - openTicks * 3);
            drawIdentityCard(g, minecraft, identityX + slide, panelY, identityW,
                    mouseX, mouseY);

            drawTexture(g, PROFILE_TEXTURE, panelX + slide, profileY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, DAILY_TEXTURE, panelX + slide, dailyY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, PASS_TEXTURE, panelX + slide, passY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, MILESTONE_TEXTURE, panelX + slide, milestoneY,
                    panelW, buttonH, mouseX, mouseY);

            int rankingW = panelW * 72 / 100;
            drawSmallActionButton(g, panelX + (panelW - rankingW) / 2 + slide,
                    bottomY, rankingW, smallButtonH, "RANKING");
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