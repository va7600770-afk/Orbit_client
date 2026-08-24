package fun.exort.module.list.combat;

import com.google.common.eventbus.Subscribe;
import fun.exort.event.list.EventUpdate;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

@ModuleInformation(moduleName = "FightAura", moduleCategory = ModuleCategory.COMBAT)
public class FightAura extends Module {

    // ПУБЛИЧНОЕ ПОЛЕ ЦЕЛИ (Сюда TargetHUD будет смотреть!)
    public static PlayerEntity target;

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            target = null;
            return;
        }

        // Ищем БЛИЖАЙШЕГО игрока в радиусе 3 блоков
        target = findTarget(3.0F);

        if (target != null) {
            // Проверка КД атаки
            if (mc.player.getAttackCooldownProgress(0.0F) >= 0.93F) {
                // Атакуем и машем рукой
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    // Метод для поиска лучшей (ближайшей) цели
    private PlayerEntity findTarget(float range) {
        PlayerEntity closestPlayer = null;
        float minDistance = range;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || !player.isAlive()) continue;

            float distance = mc.player.distanceTo(player);
            if (distance <= minDistance) {
                minDistance = distance;
                closestPlayer = player;
            }
        }

        return closestPlayer;
    }

    @Override
    public void onDisable() {
        // Когда выключаем Ауру — сбрасываем цель, чтобы TargetHUD исчезал
        target = null;
        super.onDisable();
    }
}