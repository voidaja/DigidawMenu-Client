package id.digidaw.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Digidaw Series client menu with supplied blue pixel-art textures. */
public final class DigidawMenuScreen extends Screen {
    private String page = "MAIN";
    private int openTicks;

    private static final Identifier PROFILE_BACKGROUND_TEXTURE = texture("profile_background");
    private static final Identifier PROFILE_TEXTURE = texture("profile_button");
    private static final Identifier PROFILE_FRAME_TEXTURE = texture("profile_frame");
    private static final Identifier DAILY_TEXTURE = texture("dailyquest_button");
    private static final Identifier PASS_TEXTURE = texture("levelpass_button");
    private static final Identifier MILESTONE_TEXTURE = texture("milestone_button");
    private static final Identifier RANKING_TEXTURE = texture("ranking_button");

    private int panelX, panelY, panelW, buttonH, gap;
    private int identityW, identityX, identityH, profileY, dailyY, passY, milestoneY, bottomY;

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

        if ("PROFILE".equals(page)) {
            Button close = Button.builder(Component.empty(), b -> {
                page = "MAIN";
                rebuildWidgets();
            }).bounds(width - 104, 12, 76, 76).build();
            close.setAlpha(0.0F);
            addRenderableWidget(close);
            return;
        }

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
        identityW = panelW;
        identityX = panelX;
        identityH = Math.max(72, identityW * 111 / 474);
        int totalH = identityH + 14 + buttonH * 5 + gap * 5;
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
        addButton(panelX, bottomY, panelW, buttonH, "RANKING");
    }

    private void addButton(int x, int y, int w, int h, String target) {
        Button hitbox = Button.builder(Component.empty(), b -> {
            page = target;
            rebuildWidgets();
        }).bounds(x, y, w, h).build();
        hitbox.setAlpha(0.0F);
        addRenderableWidget(hitbox);
    }

    /** Render only the supplied crown PNG, preserving its square aspect ratio. */
    private void drawRankingButton(GuiGraphicsExtractor g, int x, int y,
                                   int w, int h) {
        int iconSize = Math.min(96, Math.max(1, h - 8));
        int iconX = x + (w - iconSize) / 2;
        int iconY = y + (h - iconSize) / 2;
        g.blit(RANKING_TEXTURE, iconX, iconY, iconX + iconSize, iconY + iconSize,
                0.0F, 1.0F, 0.0F, 1.0F);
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

        drawTexture(g, PROFILE_FRAME_TEXTURE, x, y, cardW, identityH, mouseX, mouseY);
        if (minecraft.player != null) {
            int faceSize = identityH * 76 / 100;
            int faceX = x + cardW * 24 / 1000;
            int faceY = y + (identityH - faceSize) / 2;
            PlayerFaceExtractor.extractRenderState(
                    g, minecraft.player.getSkin(), faceX, faceY, faceSize);
        }

        g.text(font, playerName, x + cardW * 27 / 100,
                y + identityH * 31 / 100, 0xFFFFFFFF, true);
        g.text(font, levelText + "  [" + rankText + "]",
                x + cardW * 27 / 100, y + identityH * 62 / 100,
                0xFF62E8FF, true);
    }

    private int customStat(Minecraft minecraft, Identifier stat) {
        if (minecraft.player == null || minecraft.player.getStats() == null) return 0;
        return minecraft.player.getStats().getValue(Stats.CUSTOM, stat);
    }

    private int totalBlocksMined(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.getStats() == null) return 0;
        return BuiltInRegistries.BLOCK.stream()
                .mapToInt(block -> minecraft.player.getStats().getValue(Stats.BLOCK_MINED, block))
                .sum();
    }

    private int totalBlocksPlaced(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.getStats() == null) return 0;
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BlockItem)
                .mapToInt(item -> minecraft.player.getStats().getValue(Stats.ITEM_USED, item))
                .sum();
    }

    private int totalItemsCrafted(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.getStats() == null) return 0;
        return BuiltInRegistries.ITEM.stream()
                .mapToInt(item -> minecraft.player.getStats().getValue(Stats.ITEM_CRAFTED, item))
                .sum();
    }

    private String formatPlayTicks(int ticks) {
        long minutes = Math.max(0L, ticks) / 20L / 60L;
        return (minutes / 60L) + "h " + (minutes % 60L) + "m";
    }

    private String formatDistance(int centimeters) {
        return String.format(java.util.Locale.ROOT, "%.1f km",
                Math.max(0, centimeters) / 100000.0);
    }

    private String playTime(Minecraft minecraft) {
        long minutes = customStat(minecraft, Stats.PLAY_TIME) / 20L / 60L;
        return (minutes / 60) + "h " + (minutes % 60) + "m";
    }

    private String distance(Minecraft minecraft) {
        return String.format(java.util.Locale.ROOT, "%.1f km",
                customStat(minecraft, Stats.WALK_ONE_CM) / 100000.0);
    }

    private int mixColor(int a, int b, float t) {
        int aa = (a >>> 24) & 255, ar = (a >>> 16) & 255;
        int ag = (a >>> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >>> 16) & 255;
        int bg = (b >>> 8) & 255, bb = b & 255;
        int ca = Math.round(aa + (ba - aa) * t);
        int cr = Math.round(ar + (br - ar) * t);
        int cg = Math.round(ag + (bg - ag) * t);
        int cb = Math.round(ab + (bb - ab) * t);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
    }

    /** Rounded horizontal gradient, matching the supplied pill controls. */
    private void roundedGradient(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                 int radius, int left, int right) {
        int bands = Math.max(24, Math.min(64, w / 4));
        for (int i = 0; i < bands; i++) {
            int x1 = x + i * w / bands;
            int x2 = x + (i + 1) * w / bands + 1;
            float t = (float) i / Math.max(1, bands - 1);
            int dx = Math.min(x1 - x, x + w - x2);
            int inset = dx >= radius ? 0
                    : radius - (int) Math.sqrt(Math.max(0, radius * radius - (radius - dx) * (radius - dx)));
            g.fill(x1, y + inset, x2, y + h - inset, mixColor(left, right, t));
        }
    }

    private void roundedPanel(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              int radius, int color) {
        for (int row = 0; row < h; row++) {
            int dy = Math.min(row, h - 1 - row);
            int inset = dy >= radius ? 0
                    : radius - (int) Math.sqrt(Math.max(0, radius * radius - (radius - dy) * (radius - dy)));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private void drawArmorSlot(GuiGraphicsExtractor g, Minecraft minecraft,
                               EquipmentSlot slot, int x, int y, int size) {
        int radius = Math.max(18, size / 4);
        roundedPanel(g, x, y, size, size, radius, 0x667F91B2);
        roundedPanel(g, x + 5, y + 5, size - 10, size - 10,
                Math.max(12, radius - 5), 0x33222B55);
        if (minecraft.player == null) return;
        ItemStack stack = minecraft.player.getItemBySlot(slot);
        if (!stack.isEmpty()) {
            int itemX = x + (size - 24) / 2;
            int itemY = y + (size - 24) / 2;
            g.item(stack, itemX, itemY);
            g.itemDecorations(font, stack, itemX, itemY);
        }
    }

    private void drawProfileStat(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                 String icon, String line1, String line2, String value) {
        roundedGradient(g, x, y, w, h, h / 2, 0xFF8951F0, 0xFF55D7E0);
        g.text(font, icon, x + 15, y + h / 2 - 10, 0x99501B9D, false);
        int labelX = x + 22;
        if (line2.isEmpty()) {
            g.text(font, line1, labelX, y + h / 2 - 4, 0xFFFFFFFF, true);
        } else {
            g.text(font, line1, labelX, y + h / 2 - 10, 0xFFFFFFFF, true);
            g.text(font, line2, labelX, y + h / 2 + 1, 0xFFFFFFFF, true);
        }
        if (!value.isEmpty()) {
            int valueW = font.width(value);
            g.text(font, value, x + w - valueW - 14, y + h / 2 - 4,
                    0xFFFFFFFF, true);
        }
    }

    private void drawProfilePage(GuiGraphicsExtractor g, Minecraft minecraft,
                                 int mouseX, int mouseY) {
        // Use the exact supplied profile mockup as the complete page background.
        // Only dynamic player data is drawn over it.
        g.blit(PROFILE_BACKGROUND_TEXTURE, 0, 0, width, height,
                0.0F, 1.0F, 0.0F, 1.0F);

        // Armor slots: top-left helmet, top-right chestplate,
        // bottom-left leggings, bottom-right boots.
        if (minecraft.player != null) {
            int itemSize = Math.max(24, Math.min(40, height * 4 / 100));
            // Coordinates are the exact centers of the four armor wells in the supplied PNG.
            int[] armorX = {width * 85 / 1000, width * 184 / 1000,
                    width * 85 / 1000, width * 184 / 1000};
            // Lift the icons slightly so they sit visually centered in the four armor wells.
            int[] armorY = {height * 366 / 1000, height * 366 / 1000,
                    height * 507 / 1000, height * 507 / 1000};
            EquipmentSlot[] slots = {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = minecraft.player.getItemBySlot(slots[i]);
                if (!stack.isEmpty()) {
                    // Scale around the actual slot center (not the item's top-left corner).
                    g.pose().pushMatrix();
                    g.pose().translate((float) armorX[i], (float) armorY[i]);
                    g.pose().scale(1.5F, 1.5F);
                    g.item(stack, -8, -8);
                    g.itemDecorations(font, stack, -8, -8);
                    g.pose().popMatrix();
                }
            }

            // Live 3D player model in the empty center area of the supplied design.
            // Keep the full player visible and leave breathing room around the model.
            int previewLeft = width * 28 / 100;
            int previewRight = width * 55 / 100;
            // Shift the preview bounds down a little without changing the model scale.
            int previewTop = height * 10 / 100;
            int previewBottom = height * 78 / 100;
            // The inventory renderer's scale is larger than the model's visible pixel height.
            // A fixed cap prevents the player from being cropped on high-resolution screens.
            int previewSize = Math.min(250, Math.max(110, height * 28 / 100));
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g, previewLeft, previewTop, previewRight, previewBottom,
                    previewSize, 0.0F, (float) mouseX, (float) mouseY,
                    minecraft.player);
        }

        // Nickname and level are written inside the two supplied gradient pills.
        String playerName = minecraft.getUser().getName();
        String identity = serverIdentity(minecraft);
        Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
        Matcher rankMatcher = RANK_PATTERN.matcher(identity);
        String levelText = levelMatcher.find()
                ? "Lv." + levelMatcher.group(1) : "Lv.--";
        String rankText = rankMatcher.find() ? " [" + rankMatcher.group(1) + "]" : "";

        // Center both identity lines in the two supplied gradient name pills.
        int identityCenterX = width * 408 / 1000;
        int nameTextY = height * 793 / 1000;
        int levelTextY = height * 838 / 1000;
        g.centeredText(font, playerName, identityCenterX, nameTextY, 0xFFFFFFFF);
        g.centeredText(font, levelText + rankText, identityCenterX, levelTextY,
                0xFFFFFFFF);

        // The supplied background already contains all labels, icons and pill shapes.
        // Draw values only, aligned to the right side of each statistic pill.
        ProfileStatsPayload serverStats = ProfileStatsData.get();
        String[] values;
        if (serverStats != null) {
            // Values supplied by the DigidawMenu server plugin for this logged-in player.
            values = new String[] {
                    Integer.toString(serverStats.deaths()),
                    formatPlayTicks(serverStats.playTicks()),
                    Integer.toString(serverStats.blocksBroken()),
                    Integer.toString(serverStats.blocksPlaced()),
                    Integer.toString(serverStats.mobKills()),
                    Integer.toString(serverStats.playerKills()),
                    formatDistance(serverStats.distanceWalkedCm()),
                    Integer.toString(serverStats.jumps()),
                    Integer.toString(serverStats.fishCaught()),
                    Integer.toString(serverStats.animalsBred()),
                    Integer.toString(serverStats.trades()),
                    Integer.toString(serverStats.itemsCrafted())
            };
        } else {
            // Fallback for singleplayer or servers that do not have the DigidawMenu plugin.
            values = new String[] {
                    Integer.toString(customStat(minecraft, Stats.DEATHS)),
                    playTime(minecraft),
                    Integer.toString(totalBlocksMined(minecraft)),
                    Integer.toString(totalBlocksPlaced(minecraft)),
                    Integer.toString(customStat(minecraft, Stats.MOB_KILLS)),
                    Integer.toString(customStat(minecraft, Stats.PLAYER_KILLS)),
                    distance(minecraft),
                    Integer.toString(customStat(minecraft, Stats.JUMP)),
                    Integer.toString(customStat(minecraft, Stats.FISH_CAUGHT)),
                    Integer.toString(customStat(minecraft, Stats.ANIMALS_BRED)),
                    Integer.toString(customStat(minecraft, Stats.TRADED_WITH_VILLAGER)),
                    Integer.toString(totalItemsCrafted(minecraft))
            };
        }

        int[] rowCenters = {
                height * 247 / 1000, height * 353 / 1000,
                height * 458 / 1000, height * 562 / 1000,
                height * 666 / 1000, height * 770 / 1000
        };
        int leftValueRight = width * 748 / 1000;
        int rightValueRight = width * 940 / 1000;
        for (int row = 0; row < 6; row++) {
            String leftValue = values[row * 2];
            String rightValue = values[row * 2 + 1];
            g.text(font, leftValue,
                    leftValueRight - font.width(leftValue),
                    rowCenters[row] - 4, 0xFFFFFFFF, true);
            g.text(font, rightValue,
                    rightValueRight - font.width(rightValue),
                    rowCenters[row] - 4, 0xFFFFFFFF, true);
        }
    }

    private void drawIdentityCardOnMain(GuiGraphicsExtractor g, Minecraft minecraft,
                                        int x, int y, int cardW, int mouseX, int mouseY) {
        String playerName = minecraft.getUser().getName();
        String identity = serverIdentity(minecraft);
        Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
        Matcher rankMatcher = RANK_PATTERN.matcher(identity);
        String levelText = levelMatcher.find()
                ? "Lv." + levelMatcher.group(1) : "LEVEL --";
        String rankText = rankMatcher.find()
                ? rankMatcher.group(1) : "DIGIDAW SERIES";

        drawTexture(g, PROFILE_FRAME_TEXTURE, x, y, cardW, identityH, mouseX, mouseY);
        if (minecraft.player != null) {
            int faceSize = identityH * 76 / 100;
            int faceX = x + cardW * 24 / 1000;
            int faceY = y + (identityH - faceSize) / 2;
            PlayerFaceExtractor.extractRenderState(
                    g, minecraft.player.getSkin(), faceX, faceY, faceSize);
        }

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

        if ("PROFILE".equals(page)) {
            drawProfilePage(g, minecraft, mouseX, mouseY);
            super.extractRenderState(g, mouseX, mouseY, delta);
            return;
        }

        if ("MAIN".equals(page) && minecraft.player != null) {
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

        super.extractRenderState(g, mouseX, mouseY, delta);

        if ("MAIN".equals(page)) {
            int slide = Math.max(0, 18 - openTicks * 3);
            drawIdentityCardOnMain(g, minecraft, identityX + slide, panelY, identityW,
                    mouseX, mouseY);

            drawTexture(g, PROFILE_TEXTURE, panelX + slide, profileY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, DAILY_TEXTURE, panelX + slide, dailyY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, PASS_TEXTURE, panelX + slide, passY,
                    panelW, buttonH, mouseX, mouseY);
            drawTexture(g, MILESTONE_TEXTURE, panelX + slide, milestoneY,
                    panelW, buttonH, mouseX, mouseY);

            drawRankingButton(g, panelX + slide, bottomY, panelW, buttonH);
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
