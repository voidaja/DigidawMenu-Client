package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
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
    private static final Identifier PROFILE_FRAME_TEXTURE = texture("profile_frame");
    private static final Identifier DAILY_TEXTURE = texture("dailyquest_button");
    private static final Identifier PASS_TEXTURE = texture("levelpass_button");
    private static final Identifier MILESTONE_TEXTURE = texture("milestone_button");
    private static final Identifier RANKING_TEXTURE = texture("ranking_button");

    private int panelX, panelY, panelW, buttonH, gap;
    private int identityW, identityX, identityH, profileY, dailyY, passY, milestoneY, bottomY;
    // ranking_button.png is a square 64x64 texture; render it at its native dimensions.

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
        // Keep the identity card the same width as the menu buttons.
        identityW = panelW;
        identityX = panelX;
        identityH = Math.max(72, identityW * 111 / 474);
        int rankingSize = 64;

        int totalH = identityH + 14 + buttonH * 4 + gap * 4 + rankingSize;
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
        addButton(panelX + (panelW - rankingSize) / 2, bottomY,
                rankingSize, rankingSize, "RANKING");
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

    private void drawRankingButton(GuiGraphicsExtractor g, int x, int y, int size,
                                   int mouseX, int mouseY) {
        // The supplied crown button is the complete control: no extra label.
        drawTexture(g, RANKING_TEXTURE, x, y, size, size, mouseX, mouseY);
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
        String playerName = minecraft.getUser().getName();
        String identity = serverIdentity(minecraft);
        Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
        Matcher rankMatcher = RANK_PATTERN.matcher(identity);
        String levelText = levelMatcher.find()
                ? "Lv." + levelMatcher.group(1) : "LEVEL --";
        String rankText = rankMatcher.find()
                ? rankMatcher.group(1) : "DIGIDAW SERIES";

        // Fit the head into the left portrait window. Draw the face first,
        // then redraw the supplied frame over it so the cyan border is never covered.
        if (minecraft.player != null) {
            int faceSize = identityH * 80 / 100;
            int faceX = x + cardW * 25 / 1000;
            int faceY = y + (identityH - faceSize) / 2;
            // Draw the actual skin face directly from the player's 64x64 skin.
            // The extractor path can leave the portrait blank on Minecraft 26.3.
            var skin = minecraft.player.getSkin();
            Identifier skinTexture = skin.body().texturePath();
            // Standard 64x64 player-skin UVs: base head is (8,8), hat overlay is (40,8).
            // The previous overlay sampled y=48 and the wrong 8x16 region.
            // blit expects UV bounds (u0, u1, v0, v1), not origin + size.
            // The previous call passed identical bounds and sampled a zero-area region.
            g.blit(skinTexture, faceX, faceY, faceX + faceSize, faceY + faceSize,
                    8.0F / 64.0F, 16.0F / 64.0F,
                    8.0F / 64.0F, 16.0F / 64.0F);
            // Hat/outer-head layer, overlaid with the same face-sized quad.
            g.blit(skinTexture, faceX, faceY, faceX + faceSize, faceY + faceSize,
                    40.0F / 64.0F, 48.0F / 64.0F,
                    8.0F / 64.0F, 16.0F / 64.0F);
        }
        drawTexture(g, PROFILE_FRAME_TEXTURE, x, y, cardW, identityH, mouseX, mouseY);

        // Text sits directly on the supplied dark-blue nameplate.
        g.text(font, playerName, x + cardW * 27 / 100,
                y + identityH * 31 / 100, 0xFFFFFFFF, true);
        g.text(font, levelText + "  [" + rankText + "]",
                x + cardW * 27 / 100, y + identityH * 62 / 100,
                0xFF62E8FF, true);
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

            int rankingSize = 64;
            drawRankingButton(g, panelX + (panelW - rankingSize) / 2 + slide,
                    bottomY, rankingSize, mouseX, mouseY);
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