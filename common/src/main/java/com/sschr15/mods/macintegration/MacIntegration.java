/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration;

import ca.weblite.objc.Proxy;
import com.sschr15.mods.macintegration.inputs.MacosInputs;
import com.sschr15.mods.macintegration.notch.LegacyFullscreen;
import com.sun.jna.Pointer;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.sdl.SDL;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.NativeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@ApiStatus.Internal
public class MacIntegration {
    public static final Logger LOGGER = LoggerFactory.getLogger(MacIntegration.class);
    public static final Platform platform = loadPlatform();
    
    private static Platform loadPlatform() {
        Iterable<ServiceLoader.Provider<Platform>> providers = ServiceLoader.load(Platform.class).stream()::iterator;
        RuntimeException exception = new RuntimeException("No platform provider found!");
        for (ServiceLoader.Provider<Platform> provider : providers) {
            try {
                return provider.get();
            } catch (ServiceConfigurationError e) {
                LOGGER.debug("Skipping provider for {}", provider.type(), e);
                exception.addSuppressed(e);
            }
        }
        throw exception;
    }

    public static void loadConfig() {
        try {
            Path config = MacIntegration.platform.getConfigPath();
            if (!Files.isRegularFile(config)) return;
            Properties properties = new Properties();
            try (var is = Files.newInputStream(config)) {
                properties.load(is);
            }

//            if (properties.containsKey("ctrl_click")) {
//                MacosInputs.CONTROL_CLICK_IS_RIGHT_CLICK.set(Boolean.parseBoolean(properties.getProperty("ctrl_click")));
//            }
            if (properties.containsKey("fullscreen_mode")) {
                LegacyFullscreen.IMPLEMENTATION.set(LegacyFullscreen.FullscreenImplementation.valueOf(properties.getProperty("fullscreen_mode").toUpperCase(Locale.ROOT)));
            }
        } catch (Throwable t) {
            LOGGER.error("Failed to load saved config", t);
        }
    }

    public static void saveConfig() {
        Properties properties = new Properties();
//        properties.setProperty("ctrl_click", MacosInputs.CONTROL_CLICK_IS_RIGHT_CLICK.get().toString());
        properties.setProperty("fullscreen_mode", LegacyFullscreen.IMPLEMENTATION.get().name().toLowerCase(Locale.ROOT));

        Path config = MacIntegration.platform.getConfigPath();
        try (var os = Files.newOutputStream(config)) {
            properties.store(os, null);
        } catch (IOException e) {
            MacIntegration.LOGGER.error("Failed to write config", e);
        }
    }

    /** this is meant solely as information to help passersby */
    @Retention(RetentionPolicy.CLASS)
    public @interface NativeType {
        String value();
    }

    public static Proxy getWindow(@NativeType("SDL_Window *") long handle) {
        if (handle == 0L) handle = Minecraft.getInstance().getWindow().handle();
        @NativeType("SDL_PropertiesID") int properties = SDLVideo.SDL_GetWindowProperties(handle);
        @NativeType("void *") long ptr = SDLProperties.SDL_GetPointerProperty(properties, SDLVideo.SDL_PROP_WINDOW_COCOA_WINDOW_POINTER, 0);
        if (ptr == 0) throw new NullPointerException("SDL_PROP_WINDOW_COCOA_WINDOW_POINTER returned a null pointer");
        @NativeType("id") Proxy window = new Proxy(new Pointer(ptr));
        return window;
    }
    
    public static Proxy getWindow() {
        return getWindow(0L);
    }
}
