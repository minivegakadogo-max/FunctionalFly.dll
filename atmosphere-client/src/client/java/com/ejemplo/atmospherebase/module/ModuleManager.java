package com.ejemplo.atmospherebase.module;

import com.ejemplo.atmospherebase.module.modules.AutoSprintModule;
import com.ejemplo.atmospherebase.module.modules.CoordinatesModule;
import com.ejemplo.atmospherebase.module.modules.HudModule;
import com.ejemplo.atmospherebase.module.modules.SessionStatsModule;
import net.minecraft.client.Minecraft;

import java.util.Comparator;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = List.of(
            new AutoSprintModule(),
            new HudModule(),
            new CoordinatesModule(),
            new SessionStatsModule()
    );

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getEnabledModules() {
        return modules.stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparing(Module::name))
                .toList();
    }

    public <T extends Module> boolean isEnabled(Class<T> type) {
        return modules.stream()
                .filter(type::isInstance)
                .map(Module::isEnabled)
                .findFirst()
                .orElse(false);
    }

    public void tick(Minecraft client) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick(client);
            }
        }
    }
}
