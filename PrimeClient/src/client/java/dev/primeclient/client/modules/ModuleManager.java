package dev.primeclient.client.modules;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<>();

    public void register(ClientModule module) {
        modules.add(module);
    }

    public List<ClientModule> all() {
        return List.copyOf(modules);
    }

    public List<ClientModule> enabled() {
        return modules.stream().filter(ClientModule::enabled).toList();
    }

    public ClientModule byName(String name) {
        return modules.stream()
                .filter(module -> module.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown module: " + name));
    }

    public void tick(Minecraft client) {
        for (ClientModule module : modules) {
            if (module.enabled()) {
                module.tick(client);
            }
        }
    }
}
