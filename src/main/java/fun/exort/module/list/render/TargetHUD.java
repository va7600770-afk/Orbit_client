package fun.exort.module.list.render;

import com.google.common.eventbus.Subscribe;
import fun.exort.event.list.EventHUD;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.list.combat.FightAura;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;

@SuppressWarnings("all")
@ModuleInformation(moduleName = "TargetHUD", moduleCategory = ModuleCategory.RENDER)
public class TargetHUD extends Module {

    public TargetHUD() {
    }

    @Subscribe
    public void onRenderHUD(EventHUD event) {
        if (mc.player == null || mc.world == null) return;

        PlayerEntity target = FightAura.target;

        if (target != null) {
            renderHUD(event.getDrawContext(), target); 
        }
    }

    private void renderHUD(DrawContext context, PlayerEntity target) {
        if (target == null || !target.isAlive() || context == null) return;

        int x = 100;
        int y = 100;
        int width = 150;
        int height = 42;

        // 1. Темный полупрозрачный фон
        context.fill(x, y, x + width, y + height, 0xAA101010);

        // 2. Аватарка (Отрисовка головы через PlayerSkinDrawer и метод getSkinTextures())
        if (target instanceof AbstractClientPlayerEntity player) {
            // Передаем весь объект SkinTextures, а не только Identifier!
            PlayerSkinDrawer.draw(context, player.getSkinTextures(), x + 5, y + 5, 32);
        }

        // 3. Ник цели
        context.drawText(mc.textRenderer, target.getName().getString(), x + 42, y + 6, 0xFFFFFFFF, true);

        // 4. Полоска HP
        float hp = target.getHealth() + target.getAbsorptionAmount();
        float maxHp = target.getMaxHealth() + target.getAbsorptionAmount();
        float hpPercent = Math.clamp(hp / maxHp, 0.0f, 1.0f);

        int barWidth = 100;
        int currentBarWidth = (int) (barWidth * hpPercent);

        context.fill(x + 42, y + 20, x + 42 + barWidth, y + 28, 0xFF202020);

        int hpColor = hpPercent > 0.5f ? 0xFF55FF55 : 0xFFFF5555;
        context.fill(x + 42, y + 20, x + 42 + currentBarWidth, y + 28, hpColor);

        String hpText = String.format("%.1f HP", hp);
        context.drawText(mc.textRenderer, hpText, x + 42, y + 30, 0xFFAAAAAA, false);
    }
}