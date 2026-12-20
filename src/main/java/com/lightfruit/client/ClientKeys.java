package com.lightfruit.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** The five skill keys: Z, X, C, V, F (rebindable in Controls). */
public final class ClientKeys {
    public static final String CATEGORY = "key.categories.lightfruit";

    public static final KeyMapping[] SKILLS = {
            make("key.lightfruit.z", GLFW.GLFW_KEY_Z),
            make("key.lightfruit.x", GLFW.GLFW_KEY_X),
            make("key.lightfruit.c", GLFW.GLFW_KEY_C),
            make("key.lightfruit.v", GLFW.GLFW_KEY_V),
            make("key.lightfruit.f", GLFW.GLFW_KEY_F),
    };

    private ClientKeys() {}

    private static KeyMapping make(String name, int key) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, key, CATEGORY);
    }
}
