package com.ejemplo.atmospherebase.module.modules;

import net.minecraft.client.Minecraft;
import java.lang.reflect.Method;

final class OptionAccess {
    private OptionAccess() {}

    static Double read(Minecraft client, String optionName) {
        try {
            Object option = option(client, optionName);
            Object value = option.getClass().getMethod("get").invoke(option);
            return value instanceof Number number ? number.doubleValue() : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    static boolean write(Minecraft client, String optionName, double value) {
        try {
            Object option = option(client, optionName);
            Object current = option.getClass().getMethod("get").invoke(option);
            for (Method method : option.getClass().getMethods()) {
                if (!method.getName().equals("set") || method.getParameterCount() != 1) continue;
                Class<?> parameter = method.getParameterTypes()[0];
                Object argument;
                if (parameter == int.class || parameter == Integer.class
                    || current instanceof Integer) argument = (int) Math.round(value);
                else if (parameter == float.class || parameter == Float.class
                    || current instanceof Float) argument = (float) value;
                else if (parameter == double.class || parameter == Double.class
                    || parameter == Object.class) argument = value;
                else continue;
                method.invoke(option, argument);
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
        return false;
    }

    private static Object option(Minecraft client, String name) throws ReflectiveOperationException {
        return client.options.getClass().getMethod(name).invoke(client.options);
    }
}
