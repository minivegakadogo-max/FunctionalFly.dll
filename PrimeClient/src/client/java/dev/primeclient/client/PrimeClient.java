package dev.primeclient.client;

import net.minecraft.resources.Identifier;

public final class PrimeClient {
    public static final String MOD_ID = "primeclient";
    public static final int BLUE = 0xFF55A8FF;
    public static final int DARK = 0xF0101729;

    private PrimeClient() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
