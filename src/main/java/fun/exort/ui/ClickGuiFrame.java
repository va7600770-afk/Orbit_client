package fun.exort.ui;

import com.google.common.base.Suppliers;
import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.settings.*;
import fun.exort.util.render.builders.Builder;
import fun.exort.util.render.builders.states.QuadColorState;
import fun.exort.util.render.builders.states.QuadRadiusState;
import fun.exort.util.render.builders.states.SizeState;
import fun.exort.util.render.helper.HoverUtil;
import fun.exort.util.render.msdf.MsdfFont;
import fun.exort.util.render.renderers.impl.BuiltBlur;
import fun.exort.util.render.renderers.impl.BuiltText;
import fun.exort.util.sound.CustomMusicManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

public class ClickGuiFrame extends Screen {

    // Сохраняем состояние Mute при переоткрытии
    public static boolean musicMuted = false;

    // --- Логика позиционирования и перетаскивания ---
    public float x = 219, y = 100, width = 100, height = 20;
    private boolean dragging = false;
    private float dragOffsetX, dragOffsetY;

    private static final Color CATEGORY_COLOR = new Color(89, 255, 231);
    private static final Color ENABLED_COLOR = Color.WHITE;
    private static final Color DISABLED_COLOR = new Color(131, 131, 131);
    private static final Color SETTING_COLOR = new Color(200, 200, 255);
    private static final Color MUTE_COLOR = new Color(255, 85, 85);

    private static final Supplier<MsdfFont> BIKO_FONT = Suppliers.memoize(() -> MsdfFont.builder().atlas("biko").data("biko").build());

    private Module selectedModule = null;

    public ClickGuiFrame() {
        super(Text.of("Frame"));
    }

    @Override
    protected void init() {
        super.init();
        
        // Центрирование ClickGUI по экрану
        if (client != null) {
            int totalCategories = ModuleCategory.values().length;
            float totalWidth = totalCategories * (width + 5) - 5;
            this.x = (client.getWindow().getScaledWidth() - totalWidth) / 2f;
            this.y = (client.getWindow().getScaledHeight() - 150) / 2f;
        }

        // Запуск музыки при открытии GUI
        if (!musicMuted) {
            CustomMusicManager.getInstance().scanMusic();
            CustomMusicManager.getInstance().play();
        }
    }

    @Override
    public void close() {
        super.close();
        CustomMusicManager.getInstance().stop();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        // --- Рендер виджета плеера над первой категорией ---
        float muteWidth = 120;
        float muteHeight = 16;
        float muteX = x;
        float muteY = y - muteHeight - 5;

        BuiltBlur muteBlur = Builder.blur()
                .size(new SizeState(muteWidth, muteHeight))
                .radius(new QuadRadiusState(4))
                .blurRadius(10f)
                .smoothness(1f)
                .color(new QuadColorState(new Color(20, 20, 20, 220)))
                .build();
        muteBlur.render(matrix, muteX, muteY);

        String trackName = musicMuted ? "Muted" : CustomMusicManager.getInstance().getCurrentTrackName();
        BuiltText muteText = Builder.text()
                .text("◄ " + trackName + " ►")
                .color(musicMuted ? MUTE_COLOR : CATEGORY_COLOR)
                .size(8f)
                .font(BIKO_FONT.get())
                .thickness(0.05F)
                .build();
        muteText.render(matrix, muteX + 6, muteY + 4);

        // --- Основной рендер GUI ---
        float currentX = x;
        for (ModuleCategory category : ModuleCategory.values()) {
            int moduleCount = ExortWare.getInstance().getModuleStorage().getCategory(category).size();
            float totalHeight = height + (moduleCount * (height + 5));

            if (selectedModule != null && selectedModule.getCategory() == category) {
                int settingCount = selectedModule.getSettings().size();
                totalHeight = height + ((settingCount + 1) * (height + 5));
            }

            BuiltBlur blur = Builder.blur()
                    .size(new SizeState(width, totalHeight))
                    .radius(new QuadRadiusState(4))
                    .blurRadius(12f)
                    .smoothness(1f)
                    .color(new QuadColorState(new Color(30, 30, 30, 255)))
                    .build();
            blur.render(matrix, currentX, y);

            if (selectedModule != null && selectedModule.getCategory() == category) {
                BuiltText moduleNameText = Builder.text()
                        .text(selectedModule.getName())
                        .color(CATEGORY_COLOR)
                        .size(10f)
                        .font(BIKO_FONT.get())
                        .thickness(0.05F)
                        .build();
                moduleNameText.render(matrix, currentX + width / 2 - 44, y + 6);

                float elementY = y + height + 1.5f;
                BuiltText backText = Builder.text()
                        .text("← Back")
                        .color(ENABLED_COLOR)
                        .size(10f)
                        .font(BIKO_FONT.get())
                        .thickness(0.05F)
                        .build();
                backText.render(matrix, currentX + width / 2 - 42, elementY + 6);

                elementY += height + 5;
                for (Setting setting : selectedModule.getSettings()) {
                    String displayText = setting.getName() + ": " + setting.getValueAsString();
                    BuiltText settingText = Builder.text()
                            .text(displayText)
                            .color(SETTING_COLOR)
                            .size(10f)
                            .font(BIKO_FONT.get())
                            .thickness(0.05F)
                            .build();
                    settingText.render(matrix, currentX + width / 2 - 42, elementY + 6);

                    elementY += height + 5;
                }
            } else {
                BuiltText text = Builder.text()
                        .text(category.name())
                        .color(CATEGORY_COLOR)
                        .size(10f)
                        .font(BIKO_FONT.get())
                        .thickness(0.05F)
                        .build();
                text.render(matrix, currentX + width / 2 - 44, y + 6);

                float moduleY = y + height + 1.5f;
                for (Module module : ExortWare.getInstance().getModuleStorage().getCategory(category)) {
                    BuiltText text1 = Builder.text()
                            .text(module.getName())
                            .color(module.isEnabled() ? ENABLED_COLOR.getRGB() : DISABLED_COLOR.getRGB())
                            .size(10f)
                            .font(BIKO_FONT.get())
                            .thickness(0.05F)
                            .build();
                    text1.render(matrix, currentX + width / 2 - 42, moduleY + 6);

                    moduleY += height + 5;
                }
            }

            currentX += width + 5;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float muteWidth = 120;
        float muteHeight = 16;
        float muteX = x;
        float muteY = y - muteHeight - 5;

        // Обработка клика по музыкальному виджету
        if (button == 0 && HoverUtil.isHovered(mouseX, mouseY, muteX, muteY, muteWidth, muteHeight)) {
            if (mouseX < muteX + 25) {
                // Клик на ◄ (предыдущий трек)
                CustomMusicManager.getInstance().previousTrack();
                musicMuted = false;
            } else if (mouseX > muteX + muteWidth - 25) {
                // Клик на ► (следующий трек)
                CustomMusicManager.getInstance().nextTrack();
                musicMuted = false;
            } else {
                // Клик по центру (Mute/Unmute)
                musicMuted = !musicMuted;
                if (musicMuted) {
                    CustomMusicManager.getInstance().stop();
                } else {
                    CustomMusicManager.getInstance().play();
                }
            }
            return true;
        }

        if (button == 0) {
            dragging = true;
            dragOffsetX = (float) mouseX - x;
            dragOffsetY = (float) mouseY - y;
        }

        float currentX = x;

        for (ModuleCategory category : ModuleCategory.values()) {
            List<Module> modules = ExortWare.getInstance().getModuleStorage().getCategory(category);
            int moduleCount = modules.size();
            float totalHeight = height + (moduleCount * (height + 5)) + 5;

            if (selectedModule != null && selectedModule.getCategory() == category) {
                int settingCount = selectedModule.getSettings().size();
                totalHeight = height + ((settingCount + 1) * (height + 5)) + 5;
            }

            if (HoverUtil.isHovered(mouseX, mouseY, currentX, y, width, totalHeight)) {
                dragging = false;
                if (selectedModule != null && selectedModule.getCategory() == category) {
                    float elementY = y + height + 3;

                    if (HoverUtil.isHovered(mouseX, mouseY, currentX, elementY, width, height)) {
                        if (button == 0) {
                            selectedModule = null;
                            return true;
                        }
                    }
                    elementY += height + 5;

                    for (Setting setting : selectedModule.getSettings()) {
                        if (HoverUtil.isHovered(mouseX, mouseY, currentX, elementY, width, height)) {
                            if (button == 0) {
                                handleSettingClick(setting);
                                return true;
                            }
                        }
                        elementY += height + 5;
                    }
                } else {
                    float moduleY = y + height + 3;
                    for (Module module : modules) {
                        if (HoverUtil.isHovered(mouseX, mouseY, currentX, moduleY, width, height)) {
                            if (button == 0) {
                                module.toggle();
                                return true;
                            } else if (button == 1) {
                                selectedModule = module;
                                return true;
                            }
                        }
                        moduleY += height + 5;
                    }
                }
            }
            currentX += width + 5;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            this.x = (float) mouseX - dragOffsetX;
            this.y = (float) mouseY - dragOffsetY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void handleSettingClick(Setting setting) {
        if (setting instanceof BooleanSetting) {
            BooleanSetting boolSetting = (BooleanSetting) setting;
            boolSetting.toggle();
        } else if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting) setting;
            modeSetting.cycle();
        } else if (setting instanceof NumberSetting) {
            NumberSetting numSetting = (NumberSetting) setting;
            numSetting.setValue(numSetting.getValue() + numSetting.getStep());
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
