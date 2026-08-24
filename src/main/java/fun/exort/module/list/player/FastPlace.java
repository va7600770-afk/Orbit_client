package fun.exort.module.list.player;

import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;

import java.lang.reflect.Field;
import java.util.concurrent.ThreadLocalRandom;

@ModuleInformation(moduleName = "FastPlace", moduleCategory = ModuleCategory.PLAYER)
public class FastPlace extends Module {

    public static int minDelay = 1; 
    public static int maxDelay = 2;

    private int currentCooldown = 0;

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    public void onTick() {
        if (mc == null || mc.player == null) return;

        if (mc.options.useKey.isPressed()) {
            if (currentCooldown > 0) {
                currentCooldown--;
            } else {
                resetItemUseCooldown();
                currentCooldown = getRandomDelay();
            }
        } else {
            currentCooldown = 0;
        }
    }

    private int getRandomDelay() {
        if (minDelay >= maxDelay) return minDelay;
        return ThreadLocalRandom.current().nextInt(minDelay, maxDelay + 1);
    }

    private void resetItemUseCooldown() {
        try {
            Field field;
            try {
                field = mc.getClass().getDeclaredField("itemUseCooldown");
            } catch (NoSuchFieldException e) {
                field = mc.getClass().getDeclaredField("field_1752");
            }
            field.setAccessible(true);
            field.setInt(mc, 0);
        } catch (Exception ignored) {}
    }
}