package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;

public final class SessionStatsModule extends Module {
    public SessionStatsModule() {
        super("Session Stats", "Displays the time elapsed since the client was started.", Category.VISUAL, true);
    }
}
