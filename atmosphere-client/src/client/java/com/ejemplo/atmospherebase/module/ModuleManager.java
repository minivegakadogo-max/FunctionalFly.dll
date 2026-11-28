package com.ejemplo.atmospherebase.module;

import com.ejemplo.atmospherebase.module.modules.AutoEatModule;
import com.ejemplo.atmospherebase.module.modules.AutoSprintModule;
import com.ejemplo.atmospherebase.module.modules.CoordinatesModule;
import com.ejemplo.atmospherebase.module.modules.ESPModule;
import com.ejemplo.atmospherebase.module.modules.FlyModule;
import com.ejemplo.atmospherebase.module.modules.HudModule;
import com.ejemplo.atmospherebase.module.modules.KillAuraModule;
import com.ejemplo.atmospherebase.module.modules.NoFallModule;
import com.ejemplo.atmospherebase.module.modules.SeedModule;
import com.ejemplo.atmospherebase.module.modules.SessionStatsModule;
import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.minecraft.client.Minecraft;

import java.util.Comparator;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = List.of(
            new KillAuraModule(),
            new FlyModule(),
            new AutoSprintModule(),
            new NoFallModule(),
            new AutoEatModule(),
            new ESPModule(),
            new XRayModule(),
            new HudModule(),
            new CoordinatesModule(),
            new SessionStatsModule(),
            new SeedModule()
    );

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(Category category) {
        return modules.stream()
                .filter(module -> module.category() == category)
                .toList();
    }

    public List<Module> getEnabledModules() {
        return modules.stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt(Module::nameLength).reversed())
                .toList();
    }

    public <T extends Module> boolean isEnabled(Class<T> type) {
        return getModule(type) != null && getModule(type).isEnabled();
    }

    public <T extends Module> T getModule(Class<T> type) {
        return modules.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
    }

    public void tick(Minecraft client) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick(client);
            }
        }
    }
}
