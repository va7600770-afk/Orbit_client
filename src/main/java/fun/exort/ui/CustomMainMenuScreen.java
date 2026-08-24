package fun.exort.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CustomMainMenuScreen extends Screen {

    private final Identifier BACKGROUND = Identifier.of("exortware", "gui/backmenu.png");

    public CustomMainMenuScreen() {
        super(Text.of("ExortWare Main Menu"));
    }

    @Override
    protected void init() {
        super.init();

        int buttonWidth = 200;
        int buttonHeight = 20;
        
        int startX = this.width / 2 - buttonWidth / 2;
        int startY = this.height / 2 - 40;

        // 1. Одиночная игра
        this.addDrawableChild(
            ButtonWidget.builder(
                Text.of("Одиночная игра"),
                button -> this.client.setScreen(new SelectWorldScreen(this))
            )
            .position(startX, startY)
            .size(buttonWidth, buttonHeight)
            .build()
        );

        // 2. Сетевая игра
        this.addDrawableChild(
            ButtonWidget.builder(
                Text.of("Сетевая игра"),
                button -> this.client.setScreen(new MultiplayerScreen(this))
            )
            .position(startX, startY + 24)
            .size(buttonWidth, buttonHeight)
            .build()
        );

        // 3. Настройки
        this.addDrawableChild(
            ButtonWidget.builder(
                Text.of("Настройки"),
                button -> this.client.setScreen(new OptionsScreen(this, this.client.options))
            )
            .position(startX, startY + 48)
            .size(buttonWidth, buttonHeight)
            .build()
        );

        // 4. Выход
        this.addDrawableChild(
            ButtonWidget.builder(
                Text.of("Выйти"),
                button -> this.client.scheduleStop()
            )
            .position(startX, startY + 72)
            .size(buttonWidth, buttonHeight)
            .build()
        );
    }

  @Override
public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    // 1. Полностью закрашиваем экран черным цветом, перекрывая 3D-панораму
    context.fill(0, 0, this.width, this.height, 0xFF000000);

    // 2. Отрисовываем кастомную текстуру через стандартный RenderLayer::getGuiTextured
    // Замени 1920 и 1080 на РЕАЛЬНУЮ ширину и высоту своего PNG файла (например, 256, 256)
    context.drawTexture(
        RenderLayer::getGuiTextured, 
        BACKGROUND, 
        0, 0, 
        0.0F, 0.0F, 
        this.width, this.height, 
        1920, 1080
    );

    // 3. Отрисовываем кнопки поверх
    super.render(context, mouseX, mouseY, delta);
}
}