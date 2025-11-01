package com.thijs226.grammarfix.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Comparator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ScreenCompat {
    private static final Logger LOGGER = LogManager.getLogger("grammarfix/ScreenCompat");

    private ScreenCompat() {
    }

    public static void openChat(MinecraftClient client, String initialMessage) {
        Screen chatScreen = constructChatScreen(initialMessage);
        if (chatScreen != null) {
            client.setScreen(chatScreen);
        } else {
            LOGGER.warn("Unable to construct ChatScreen; leaving chat closed.");
        }
    }

    private static Screen constructChatScreen(String initialMessage) {
        Constructor<?>[] constructors = ChatScreen.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Object[] arguments = buildArguments(constructor.getParameterTypes(), initialMessage);
            if (arguments == null) {
                continue;
            }
            try {
                Object instance = constructor.newInstance(arguments);
                if (instance instanceof Screen screen) {
                    return screen;
                }
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                LOGGER.debug("ChatScreen constructor {} failed: {}", constructor, e.toString());
            }
        }
        return null;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, String initialMessage) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Object value = resolveArgument(parameterTypes[i], initialMessage);
            if (value == Unresolved.INSTANCE) {
                return null;
            }
            arguments[i] = value;
        }
        return arguments;
    }

    private static Object resolveArgument(Class<?> type, String initialMessage) {
        if (type == String.class) {
            return initialMessage;
        }
        if (Text.class.isAssignableFrom(type)) {
            return Text.empty();
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0F;
        }
        if (type == double.class || type == Double.class) {
            return 0D;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isPrimitive()) {
            return Unresolved.INSTANCE;
        }
        return null;
    }

    private enum Unresolved {
        INSTANCE
    }
}
