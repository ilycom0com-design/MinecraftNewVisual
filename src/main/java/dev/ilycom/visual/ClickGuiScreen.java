package dev.ilycom.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xF20A0B10;
    private static final int PANEL = 0xFF11131B;
    private static final int PANEL_HOVER = 0xFF1A1D28;
    private static final int BORDER = 0xFF292D3A;
    private static final int MUTED = 0xFF9299AA;
    private static final int WHITE = 0xFFF2F4FA;
    private static final int ACCENT = 0xFF78A9FF;
    private int tab = 0;
    private int viewHand = 0;
    private int left, top, widthGui, heightGui;
    private int sideWidth = 142;
    private float openProgress = 0.0f;
    private boolean closing = false;

    public ClickGuiScreen() {
        super(Text.literal("Minecraft New Visual"));
    }

    private void layout() {
        widthGui = Math.min(650, width - 24);
        heightGui = Math.min(460, height - 24);
        left = (width - widthGui) / 2;
        top = (height - heightGui) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();
        openProgress = Math.min(1.0f, openProgress + delta * 0.12f);
        if (closing) openProgress = Math.max(0.0f, openProgress - delta * 0.18f);
        int fade = (int)(185 * openProgress);
        ctx.fill(0, 0, width, height, (fade << 24));
        ctx.getMatrices().push();
        float menuScale = 0.94f + 0.06f * openProgress;
        ctx.getMatrices().translate(width / 2.0f, height / 2.0f, 0);
        ctx.getMatrices().scale(menuScale, menuScale, 1.0f);
        ctx.getMatrices().translate(-width / 2.0f, -height / 2.0f, 0);
        rounded(ctx, left, top, widthGui, heightGui, 13, BG);
        rounded(ctx, left, top, widthGui, 42, 13, 0xFF10131B);
        ctx.fill(left, top + 30, left + widthGui, top + 42, 0xFF10131B);
        ctx.fill(left + sideWidth, top + 42, left + widthGui, top + heightGui - 1, 0xFF0D0F15);
        rounded(ctx, left + 12, top + 10, 22, 22, 7, ACCENT);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("M"), left + 23, top + 17, 0xFF07101F);
        ctx.drawTextWithShadow(textRenderer, Text.literal("MINECRAFT"), left + 43, top + 10, WHITE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("NEW VISUAL"), left + 43, top + 22, MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  ·  ЗАКРЫТЬ"), left + widthGui - 145, top + 17, MUTED);

        rounded(ctx, left + 9, top + 52, sideWidth - 18, heightGui - 64, 9, 0xFF0B0D13);
        String[] names = {"Обзор", "Кристаллы", "Шляпа", "ViewModel", "HUD", "Настройки"};
        String[] icons = {"O", "C", "H", "V", "H", "S"};
        for (int i = 0; i < names.length; i++) {
            int ny = top + 64 + i * 39;
            boolean selected = tab == i;
            boolean hover = inside(mouseX, mouseY, left + 15, ny, sideWidth - 30, 31);
            if (selected || hover) rounded(ctx, left + 15, ny, sideWidth - 30, 31, 7, selected ? 0xFF202A3C : PANEL_HOVER);
            if (selected) rounded(ctx, left + 15, ny + 5, 3, 21, 2, ACCENT);
            ctx.drawTextWithShadow(textRenderer, Text.literal(icons[i]), left + 26, ny + 10, selected ? ACCENT : MUTED);
            ctx.drawTextWithShadow(textRenderer, Text.literal(names[i]), left + 47, ny + 10, selected ? WHITE : MUTED);
        }
        ctx.drawTextWithShadow(textRenderer, Text.literal("FABRIC 1.21.4"), left + 22, top + heightGui - 30, MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal("v1.0.0"), left + 22, top + heightGui - 18, 0xFF626A7A);

        int cx = left + sideWidth + 20;
        int cw = widthGui - sideWidth - 40;
        int cy = top + 53;
        if (tab == 0) drawOverview(ctx, mouseX, mouseY, cx, cy, cw);
        else if (tab == 1) drawCrystals(ctx, mouseX, mouseY, cx, cy, cw);
        else if (tab == 2) drawHat(ctx, mouseX, mouseY, cx, cy, cw);
        else if (tab == 3) drawViewModel(ctx, mouseX, mouseY, cx, cy, cw);
        else if (tab == 4) drawHud(ctx, mouseX, mouseY, cx, cy, cw);
        else drawSettings(ctx, mouseX, mouseY, cx, cy, cw);
        ctx.getMatrices().pop();
        if (closing && openProgress <= 0.01f && client != null) client.setScreen(null);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawOverview(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "Добро пожаловать", "Твои визуальные эффекты — в одном месте.");
        y += 49;
        featureCard(ctx, mx, my, x, y, w, "Crystal ESP", "Кристаллы вращаются вокруг других игроков.", ModConfig.INSTANCE.crystalEsp);
        y += 72;
        featureCard(ctx, mx, my, x, y, w, "China Hat", "Полупрозрачная конусная шляпа над твоим персонажем.", ModConfig.INSTANCE.chinaHat);
        y += 82;
        featureCard(ctx, mx, my, x, y, w, "WallHack", "Контуры сущностей видны сквозь блоки.", ModConfig.INSTANCE.wallHack);
    }

    private void drawCrystals(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "Crystal ESP", "Настрой цвет и цели, вокруг которых появляются кристаллы.");
        y += 49;
        featureCard(ctx, mx, my, x, y, w, "Отображение кристаллов", "Включает или выключает эффект вокруг остальных игроков.", ModConfig.INSTANCE.crystalEsp);
        y += 69;
        targetCard(ctx, mx, my, x, y, w);
        y += 39;
        setting(ctx, mx, my, x, y, w, "Количество", "Сколько кристаллов вращается вокруг цели.", ModConfig.INSTANCE.crystals + "", "−", "+", 0);
        y += 49;
        setting(ctx, mx, my, x, y, w, "Радиус орбиты", "Расстояние кристаллов от игрока.", String.format("%.2f", ModConfig.INSTANCE.crystalDistance), "−", "+", 1);
        y += 49;
        setting(ctx, mx, my, x, y, w, "Размер", "Насколько крупными выглядят кристаллы.", String.format("%.2f", ModConfig.INSTANCE.crystalSize), "−", "+", 2);
        y += 49;
        setting(ctx, mx, my, x, y, w, "Скорость вращения", "Меняет скорость движения кристаллов.", String.format("%.1f", ModConfig.INSTANCE.crystalSpeed), "−", "+", 3);
        y += 53;
        colorPalette(ctx, mx, my, x, y, w, "Цвет кристаллов", ModConfig.INSTANCE.crystalR, ModConfig.INSTANCE.crystalG, ModConfig.INSTANCE.crystalB);
    }

    private void drawHat(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "China Hat", "Настрой размер, высоту и цвет своей шляпы.");
        y += 49;
        featureCard(ctx, mx, my, x, y, w, "Отображение шляпы", "Показывает или скрывает декоративный конус над тобой.", ModConfig.INSTANCE.chinaHat);
        y += 78;
        setting(ctx, mx, my, x, y, w, "Радиус", "Ширина основания конуса.", String.format("%.2f", ModConfig.INSTANCE.hatRadius), "−", "+", 4);
        y += 55;
        setting(ctx, mx, my, x, y, w, "Высота", "Высота конуса над головой.", String.format("%.2f", ModConfig.INSTANCE.hatHeight), "−", "+", 5);
        y += 63;
        colorPalette(ctx, mx, my, x, y, w, "Цвет шляпы", ModConfig.INSTANCE.hatR, ModConfig.INSTANCE.hatG, ModConfig.INSTANCE.hatB);
    }


    private void drawViewModel(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "ViewModel", "Настрой положение предмета и руки в первом лице.");
        y += 42;
        featureCard(ctx, mx, my, x, y, w, "ViewModel", "Включает пользовательские трансформации рук.", ModConfig.INSTANCE.viewModel);
        y += 70;
        rounded(ctx, x, y, w, 30, 8, PANEL);
        int half = (w - 12) / 2;
        rounded(ctx, x + 4, y + 4, half, 22, 6, viewHand == 0 ? 0xFF34517B : 0xFF252A35);
        rounded(ctx, x + 8 + half, y + 4, half, 22, 6, viewHand == 1 ? 0xFF34517B : 0xFF252A35);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("ОСНОВНАЯ РУКА"), x + 4 + half / 2, y + 11, WHITE);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("ВТОРАЯ РУКА"), x + 8 + half + half / 2, y + 11, WHITE);
        y += 36;
        ModConfig.HandSettings hand = viewHand == 0 ? ModConfig.INSTANCE.right : ModConfig.INSTANCE.left;
        String[] labels = {"Смещение X", "Смещение Y", "Смещение Z", "Масштаб", "Поворот X", "Поворот Y", "Поворот Z"};
        float[] values = {hand.x, hand.y, hand.z, hand.scale, hand.rotX, hand.rotY, hand.rotZ};
        for (int i = 0; i < labels.length; i++) {
            viewSetting(ctx, mx, my, x, y, w, labels[i], values[i], i);
            y += 33;
        }
    }

    private void viewSetting(DrawContext ctx, int mx, int my, int x, int y, int w, String label, float value, int id) {
        rounded(ctx, x, y, w, 29, 7, PANEL);
        ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 9, y + 10, WHITE);
        String shown = id == 3 ? String.format("%.2f", value) : String.format("%.1f", value);
        int bx = x + w - 53;
        smallButton(ctx, mx, my, bx, y + 3, 19, "-");
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(shown), bx + 31, y + 10, ACCENT);
        smallButton(ctx, mx, my, bx + 34, y + 3, 19, "+");
    }

    private void changeViewValue(ModConfig.HandSettings h, int id, int direction) {
        float step = id == 3 ? 0.05f : (id <= 2 ? 0.025f : 5.0f);
        switch (id) {
            case 0 -> h.x = clamp(h.x + direction * step, -1.5f, 1.5f);
            case 1 -> h.y = clamp(h.y + direction * step, -1.5f, 1.5f);
            case 2 -> h.z = clamp(h.z + direction * step, -1.5f, 1.5f);
            case 3 -> h.scale = clamp(h.scale + direction * step, 0.1f, 2.5f);
            case 4 -> h.rotX = clamp(h.rotX + direction * step, -180f, 180f);
            case 5 -> h.rotY = clamp(h.rotY + direction * step, -180f, 180f);
            case 6 -> h.rotZ = clamp(h.rotZ + direction * step, -180f, 180f);
        }
    }

    private void drawHud(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "HUD и экран", "Информация на экране и освещение мира.");
        y += 49;
        featureCard(ctx, mx, my, x, y, w, "Координаты", "Показывать XYZ игрока в левом верхнем углу.", ModConfig.INSTANCE.showCoordinates);
        y += 72;
        featureCard(ctx, mx, my, x, y, w, "FPS", "Показывать текущую частоту кадров.", ModConfig.INSTANCE.showFps);
        y += 72;
        featureCard(ctx, mx, my, x, y, w, "Направление", "Показывать сторону света, куда ты смотришь.", ModConfig.INSTANCE.showDirection);
        y += 72;
        featureCard(ctx, mx, my, x, y, w, "FullBright", "Повышенная яркость без изменения ресурсов игры.", ModConfig.INSTANCE.fullBright);
        y += 72;
        featureCard(ctx, mx, my, x, y, w, "Keystrokes", "Показывает нажатия WASD и кнопок мыши.", ModConfig.INSTANCE.keystrokes);
    }

    private void drawSettings(DrawContext ctx, int mx, int my, int x, int y, int w) {
        heading(ctx, x, y, "Настройки", "Управление конфигурацией мода.");
        y += 55;
        actionCard(ctx, mx, my, x, y, w, "Сохранить настройки", "Записать текущие значения в minecraftnewvisual.json", "СОХРАНИТЬ", 0);
        y += 75;
        actionCard(ctx, mx, my, x, y, w, "Сбросить визуалы", "Вернуть стандартные параметры кристаллов и шляпы.", "СБРОСИТЬ", 1);
        y += 82;
        rounded(ctx, x, y, w, 70, 9, 0xFF171923);
        ctx.drawTextWithShadow(textRenderer, Text.literal("УПРАВЛЕНИЕ"), x + 12, y + 9, ACCENT);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Правый Shift — открыть или закрыть меню."), x + 12, y + 27, MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Нажми на название раздела слева, чтобы перейти."), x + 12, y + 43, MUTED);
    }

    private void heading(DrawContext ctx, int x, int y, String title, String subtitle) {
        ctx.drawTextWithShadow(textRenderer, Text.literal(title), x, y, WHITE);
        ctx.drawTextWithShadow(textRenderer, Text.literal(subtitle), x, y + 17, MUTED);
    }

    private void featureCard(DrawContext ctx, int mx, int my, int x, int y, int w, String name, String desc, boolean enabled) {
        boolean hover = inside(mx, my, x, y, w, 64);
        rounded(ctx, x, y, w, 64, 9, hover ? PANEL_HOVER : PANEL);
        rounded(ctx, x + 11, y + 12, 29, 29, 8, enabled ? 0xFF243A56 : 0xFF292B34);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(enabled ? "+" : "-"), x + 25, y + 22, enabled ? ACCENT : MUTED);
        ctx.drawTextWithShadow(textRenderer, Text.literal(name), x + 50, y + 12, WHITE);
        ctx.drawTextWithShadow(textRenderer, Text.literal(desc), x + 50, y + 29, MUTED);
        rounded(ctx, x + w - 58, y + 21, 46, 21, 7, enabled ? 0xFF244B42 : 0xFF343640);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(enabled ? "ВКЛ" : "ВЫКЛ"), x + w - 35, y + 27, enabled ? 0xFF8FE0B8 : MUTED);
    }

    private void setting(DrawContext ctx, int mx, int my, int x, int y, int w, String name, String desc, String value, String minus, String plus, int id) {
        rounded(ctx, x, y, w, 43, 8, PANEL);
        ctx.drawTextWithShadow(textRenderer, Text.literal(name), x + 10, y + 6, WHITE);
        ctx.drawTextWithShadow(textRenderer, Text.literal(desc), x + 10, y + 22, MUTED);
        int bx = x + w - 68;
        smallButton(ctx, mx, my, bx, y + 9, 19, "−");
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(value), bx + 35, y + 16, ACCENT);
        smallButton(ctx, mx, my, bx + 49, y + 9, 19, "+");
    }


    private void targetCard(DrawContext ctx, int mx, int my, int x, int y, int w) {
        rounded(ctx, x, y, w, 32, 8, PANEL);
        ctx.drawTextWithShadow(textRenderer, Text.literal("ЦЕЛИ"), x + 9, y + 11, MUTED);
        int px = x + 78;
        rounded(ctx, px, y + 5, 92, 22, 6, ModConfig.INSTANCE.crystalPlayers ? 0xFF244B42 : 0xFF252A35);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("ИГРОКИ"), px + 46, y + 12, WHITE);
        rounded(ctx, px + 99, y + 5, 92, 22, 6, ModConfig.INSTANCE.crystalMobs ? 0xFF244B42 : 0xFF252A35);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("МОБЫ"), px + 145, y + 12, WHITE);
    }

    private void colorPalette(DrawContext ctx, int mx, int my, int x, int y, int w, String label, int r, int g, int b) {
        rounded(ctx, x, y, w, 43, 8, PANEL);
        ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 10, y + 15, WHITE);
        int[] colors = {0xFF55AAFF, 0xFFFF5555, 0xFF55FF77, 0xFFFF55FF, 0xFFFFFF55, 0xFFFFFFFF, 0xFF222222};
        int start = x + w - 7 * 25 - 12;
        for (int i = 0; i < colors.length; i++) {
            int sx = start + i * 25;
            rounded(ctx, sx, y + 10, 19, 22, 6, colors[i]);
            if (((colors[i] >> 16) & 255) == r && ((colors[i] >> 8) & 255) == g && (colors[i] & 255) == b) {
                ctx.fill(sx + 7, y + 18, sx + 12, y + 23, 0xFFFFFFFF);
            }
        }
    }

    private void actionCard(DrawContext ctx, int mx, int my, int x, int y, int w, String title, String desc, String button, int id) {
        rounded(ctx, x, y, w, 65, 9, PANEL);
        ctx.drawTextWithShadow(textRenderer, Text.literal(title), x + 11, y + 11, WHITE);
        ctx.drawTextWithShadow(textRenderer, Text.literal(desc), x + 11, y + 29, MUTED);
        rounded(ctx, x + w - 91, y + 20, 80, 25, 7, inside(mx, my, x + w - 91, y + 20, 80, 25) ? 0xFF34517B : 0xFF263B59);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(button), x + w - 51, y + 28, WHITE);
    }

    private void smallButton(DrawContext ctx, int mx, int my, int x, int y, int w, String label) {
        rounded(ctx, x, y, w, 24, 6, inside(mx, my, x, y, w, 24) ? 0xFF354866 : 0xFF252A35);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + 7, WHITE);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) return super.mouseClicked(mouseX, mouseY, button);
        layout();
        for (int i = 0; i < 6; i++) {
            int ny = top + 64 + i * 39;
            if (inside(mouseX, mouseY, left + 15, ny, sideWidth - 30, 31)) { tab = i; return true; }
        }
        int x = left + sideWidth + 20;
        int w = widthGui - sideWidth - 40;
        int y = top + 58;
        ModConfig c = ModConfig.INSTANCE;
        if (tab == 0) {
            if (inside(mouseX, mouseY, x, y + 49, w, 64)) c.crystalEsp = !c.crystalEsp;
            else if (inside(mouseX, mouseY, x, y + 121, w, 64)) c.chinaHat = !c.chinaHat;
            else if (inside(mouseX, mouseY, x, y + 203, w, 64)) c.wallHack = !c.wallHack;
            else return super.mouseClicked(mouseX, mouseY, button);
        } else if (tab == 1) {
            if (inside(mouseX, mouseY, x, y + 49, w, 64)) c.crystalEsp = !c.crystalEsp;
            else if (inside(mouseX, mouseY, x + 78, y + 113, 92, 22)) c.crystalPlayers = !c.crystalPlayers;
            else if (inside(mouseX, mouseY, x + 177, y + 113, 92, 22)) c.crystalMobs = !c.crystalMobs;
            else if (hitSetting(mouseX, mouseY, x, y + 152, w)) c.crystals = clamp(c.crystals + direction(mouseX, x, w) * 1, 1, 30);
            else if (hitSetting(mouseX, mouseY, x, y + 201, w)) c.crystalDistance = clamp(c.crystalDistance + direction(mouseX, x, w) * 0.05f, 0.2f, 1.5f);
            else if (hitSetting(mouseX, mouseY, x, y + 250, w)) c.crystalSize = clamp(c.crystalSize + direction(mouseX, x, w) * 0.01f, 0.025f, 0.5f);
            else if (hitSetting(mouseX, mouseY, x, y + 299, w)) c.crystalSpeed = clamp(c.crystalSpeed + direction(mouseX, x, w) * 0.1f, 0.1f, 4.0f);
            else if (inside(mouseX, mouseY, x + w - 187, y + 352, 175, 43)) applyPalette(mouseX, x + w - 187, c, true);
            else return super.mouseClicked(mouseX, mouseY, button);
        } else if (tab == 2) {
            if (inside(mouseX, mouseY, x, y + 49, w, 64)) c.chinaHat = !c.chinaHat;
            else if (hitSetting(mouseX, mouseY, x, y + 122, w)) c.hatRadius = clamp(c.hatRadius + direction(mouseX, x, w) * 0.05f, 0.15f, 1.5f);
            else if (hitSetting(mouseX, mouseY, x, y + 177, w)) c.hatHeight = clamp(c.hatHeight + direction(mouseX, x, w) * 0.05f, 0.05f, 1.0f);
            else if (inside(mouseX, mouseY, x + w - 187, y + 240, 175, 43)) applyPalette(mouseX, x + w - 187, c, false);
            else return super.mouseClicked(mouseX, mouseY, button);
        } else if (tab == 3) {
            if (inside(mouseX, mouseY, x, y + 37, w, 64)) c.viewModel = !c.viewModel;
            else if (inside(mouseX, mouseY, x + 4, y + 107, (w - 12) / 2, 30)) viewHand = 0;
            else if (inside(mouseX, mouseY, x + 8 + (w - 12) / 2, y + 107, (w - 12) / 2, 30)) viewHand = 1;
            else {
                int rowStart = y + 143;
                int row = (int)((mouseY - rowStart) / 33);
                if (row < 0 || row > 6 || mouseY > rowStart + 29 + row * 33) return super.mouseClicked(mouseX, mouseY, button);
                int bx = x + w - 53;
                if (inside(mouseX, mouseY, bx, rowStart + row * 33 + 3, 19, 23)) changeViewValue(viewHand == 0 ? c.right : c.left, row, -1);
                else if (inside(mouseX, mouseY, bx + 34, rowStart + row * 33 + 3, 19, 23)) changeViewValue(viewHand == 0 ? c.right : c.left, row, 1);
                else return super.mouseClicked(mouseX, mouseY, button);
            }
        } else if (tab == 4) {
            if (inside(mouseX, mouseY, x, y + 49, w, 64)) c.showCoordinates = !c.showCoordinates;
            else if (inside(mouseX, mouseY, x, y + 121, w, 64)) c.showFps = !c.showFps;
            else if (inside(mouseX, mouseY, x, y + 193, w, 64)) c.showDirection = !c.showDirection;
            else if (inside(mouseX, mouseY, x, y + 265, w, 64)) c.fullBright = !c.fullBright;
            else if (inside(mouseX, mouseY, x, y + 337, w, 64)) c.keystrokes = !c.keystrokes;
            else return super.mouseClicked(mouseX, mouseY, button);
        } else {
            if (inside(mouseX, mouseY, x + w - 91, y + 75, 80, 25)) c.save();
            else if (inside(mouseX, mouseY, x + w - 91, y + 150, 80, 25)) {
                ModConfig defaults = new ModConfig();
                c.crystals = defaults.crystals; c.crystalDistance = defaults.crystalDistance;
                c.crystalSize = defaults.crystalSize; c.crystalSpeed = defaults.crystalSpeed;
                c.hatRadius = defaults.hatRadius; c.hatHeight = defaults.hatHeight;
                c.crystalEsp = defaults.crystalEsp; c.chinaHat = defaults.chinaHat;
            } else return super.mouseClicked(mouseX, mouseY, button);
        }
        c.save();
        return true;
    }

    private void applyPalette(double mouseX, int start, ModConfig c, boolean crystal) {
        int index = Math.max(0, Math.min(6, (int)((mouseX - start) / 25)));
        int[] colors = {0xFF55AAFF, 0xFFFF5555, 0xFF55FF77, 0xFFFF55FF, 0xFFFFFF55, 0xFFFFFFFF, 0xFF222222};
        int color = colors[index];
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        if (crystal) { c.crystalR = r; c.crystalG = g; c.crystalB = b; }
        else { c.hatR = r; c.hatG = g; c.hatB = b; }
    }

    private boolean hitSetting(double mx, double my, int x, int y, int w) {
        return inside(mx, my, x, y, w, 43);
    }
    private int direction(double mx, int x, int w) { return mx < x + w - 34 ? -1 : 1; }
    private int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    private float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void rounded(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w / 2, h / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            closing = true;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() { closing = true; }

    @Override
    public boolean shouldPause() { return false; }
}
