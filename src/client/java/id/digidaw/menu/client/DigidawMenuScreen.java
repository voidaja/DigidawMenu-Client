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
            addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                page = "MAIN";
                rebuildWidgets();
            }).bounds(width - 82, 16, 58, 36).build());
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

    private String playTime(Minecraft minecraft) {
        long minutes = customStat(minecraft, Stats.PLAY_TIME) / 20L / 60L;
        return (minutes / 60) + "h " + (minutes % 60) + "m";
    }

    private String distance(Minecraft minecraft) {
        return String.format(java.util.Locale.ROOT, "%.1f km",
                customStat(minecraft, Stats.WALK_ONE_CM) / 100000.0);
    }

    private void drawPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xCC17134F);
        g.outline(x, y, w, h, 0x886EA7FF);
    }

    private void drawArmorSlot(GuiGraphicsExtractor g, Minecraft minecraft,
                               EquipmentSlot slot, int x, int y, int size) {
        g.fill(x, y, x + size, y + size, 0x665D82B8);
        g.outline(x, y, size, size, 0x887FBAFF);
        if (minecraft.player == null) return;

        ItemStack stack = minecraft.player.getItemBySlot(slot);
        if (!stack.isEmpty()) {
            int itemX = x + (size - 16) / 2;
            int itemY = y + (size - 16) / 2;
            g.item(stack, itemX, itemY);
            g.itemDecorations(font, stack, itemX, itemY);
            if (minecraft.player != null && x <= minecraft.mouseHandler.xpos()
                    && minecraft.mouseHandler.xpos() <= x + size) {
                // Tooltip is handled by the normal inventory screen; the slot stays visual here.
            }
        }
    }

    private void drawStatCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              String label, String value) {
        g.fillGradient(x, y, x + w, y + h, 0xFF713CE0, 0xFF35C9D5);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0x44201469);
        g.text(font, label, x + 14, y + h / 2 - 5, 0xFFFFFFFF, true);
        int valueW = font.width(value);
        g.text(font, value, x + w - valueW - 12, y + h / 2 - 5,
                0xFFFFFFFF, true);
    }

    private void drawProfilePage(GuiGraphicsExtractor g, Minecraft minecraft,
                                 int mouseX, int mouseY) {
        g.fillGradient(0, 0, width, height, 0xFF0756B4, 0xFFD05DDB);

        int margin = Math.max(24, width * 3 / 100);
        int armorX = margin;
        int armorY = height * 19 / 100;
        int armorW = width * 22 / 100;
        int armorH = height * 45 / 100;

        int statsX = width * 57 / 100;
        int statsY = height * 14 / 100;
        int statsW = width * 40 / 100;
        int statsH = height * 72 / 100;

        drawPanel(g, armorX, armorY, armorW, armorH);
        g.centeredText(font, "ARMOR", armorX + armorW / 2, armorY + 24, 0xFFB8A1FF);

        int slotSize = Math.max(42, Math.min(76, armorW / 3));
        int slotGap = Math.max(10, slotSize / 3);
        int slotsX = armorX + (armorW - (slotSize * 2 + slotGap)) / 2;
        int slotsY = armorY + 64;
        drawArmorSlot(g, minecraft, EquipmentSlot.HEAD, slotsX, slotsY, slotSize);
        drawArmorSlot(g, minecraft, EquipmentSlot.CHEST,
                slotsX + slotSize + slotGap, slotsY, slotSize);
        drawArmorSlot(g, minecraft, EquipmentSlot.LEGS,
                slotsX, slotsY + slotSize + 10, slotSize);
        drawArmorSlot(g, minecraft, EquipmentSlot.FEET,
                slotsX + slotSize + slotGap, slotsY + slotSize + 10, slotSize);

        int previewLeft = armorX + armorW + 18;
        int previewRight = statsX - 18;
        int previewTop = height * 9 / 100;
        int previewBottom = height * 78 / 100;
        if (minecraft.player != null && previewRight > previewLeft) {
            int previewSize = Math.min(190, Math.max(100,
                    (previewBottom - previewTop) * 42 / 100));
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g, previewLeft, previewTop, previewRight, previewBottom,
                    previewSize, 0.0F, (float) mouseX, (float) mouseY, minecraft.player);
        }

        int pillW = Math.max(190, Math.min(280, (previewRight - previewLeft) * 72 / 100));
        int pillX = previewLeft + Math.max(0, (previewRight - previewLeft - pillW) / 2);
        int pillH = Math.max(34, height * 5 / 100);
        int pillY = height * 78 / 100;
        drawStatCard(g, pillX, pillY, pillW, pillH,
                minecraft.getUser().getName(), "");
        String identity = serverIdentity(minecraft);
        Matcher levelMatcher = LEVEL_PATTERN.matcher(identity);
        Matcher rankMatcher = RANK_PATTERN.matcher(identity);
        String levelText = levelMatcher.find() ? "Lv." + levelMatcher.group(1) : "Level --";
        String rankText = rankMatcher.find() ? rankMatcher.group(1) : "Series";
        drawStatCard(g, pillX, pillY + pillH + 8, pillW, pillH,
                levelText + "  [" + rankText + "]", "");

        drawPanel(g, statsX, statsY, statsW, statsH);
        String[] labels = {
                "DEATHS", "PLAYTIME",
                "BLOCKS BROKEN", "BLOCKS PLACED",
                "MOB KILLS", "PLAYER KILLS",
                "DISTANCE WALKED", "JUMPS",
                "FISH CAUGHT", "ANIMALS BRED",
                "TRADES", "ITEMS CRAFTED"
        };
        String[] values = {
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

        int innerX = statsX + statsW * 6 / 100;
        int innerY = statsY + statsH * 9 / 100;
        int columnGap = Math.max(12, statsW * 3 / 100);
        int cardW = (statsW - (innerX - statsX) * 2 - columnGap) / 2;
        int rowGap = Math.max(10, statsH * 3 / 100);
        int cardH = (statsH - (innerY - statsY) - statsH * 7 / 100 - rowGap * 5) / 6;
        cardH = Math.max(34, cardH);

        for (int i = 0; i < labels.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int x = innerX + col * (cardW + columnGap);
            int y = innerY + row * (cardH + rowGap);
            drawStatCard(g, x, y, cardW, cardH, labels[i], values[i]);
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
