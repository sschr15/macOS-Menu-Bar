/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar;

import ca.weblite.objc.Proxy;
import ca.weblite.objc.RuntimeUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.sschr15.mods.macintegration.MacIntegration;
import com.sschr15.mods.macintegration.menubar.objc.*;
import com.sschr15.mods.macintegration.notch.LegacyFullscreen;
import com.sschr15.mods.macintegration.objc.ObjCUtils;
import com.sun.jna.Pointer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MacosMenuBar implements ObjCUtils {
    private static final List<Consumer<MenuBar>> HANDLERS = new ArrayList<>();
    private static final Logger LOGGER = LoggerFactory.getLogger(MacosMenuBar.class);
    private static MenuBar menuBar;

    public static void runOnRenderThread(Runnable call) {
        if (RenderSystem.isOnRenderThread()) {
            call.run();
        } else {
            RenderSystem.queueFencedTask(call);
        }
    }

    public static void registerMenubarSetup(Consumer<MenuBar> setup) {
        if (menuBar == null) {
            HANDLERS.add(setup);
        } else {
            RenderSystem.assertOnRenderThread();
            setup.accept(menuBar);
        }
    }

    public static void refresh() {
        menuBar.update();
    }

    @ApiStatus.Internal
    public static void setup() {
        StandardMenus.init();

        runOnRenderThread(() -> {
            menuBar = new MenuBar();

            Submenu appMenu = menuBar.menu(MenuBar.PredefinedMenu.APP);
            appMenu.getByTitle("About Minecraft").ifPresent(appMenu::remove);
            appMenu.remove(0);

            appMenu.getByTitle("Settings…").ifPresent(item -> {
                Runnable action = () -> Minecraft.getInstance().gui.setScreen(new OptionsScreen(Minecraft.getInstance().gui.screen(), Minecraft.getInstance().options));
                replaceAction(item, action);
            });
            MacIntegration.platform.addModsOption(appMenu);

            Submenu window = menuBar.menu(MenuBar.PredefinedMenu.WINDOW);
            window.getByTitle("Toggle Full Screen").ifPresent(item -> {
                Runnable action = () -> {
                    LegacyFullscreen implementation = LegacyFullscreen.IMPLEMENTATION.get().implementation;
                    if (implementation.useLegacyMethod()) {
                        implementation.toggleFullscreen();
                    } else {
                        NSApp.sendProxy("mainWindow").send("toggleFullScreen:", Pointer.NULL);
                    }
                };

                replaceAction(item, action);
            });

            Submenu help = menuBar.menu(MenuBar.PredefinedMenu.HELP);
            AboutPanelHandler about = new AboutPanelHandler();
            help.add(Option.of(Component.translatable("menubar.help.about"), "loadAboutPanel:", "").setTarget(about));
            help.add(Option.of(Component.translatable("options.credits_and_attribution"), "", () -> Minecraft.getInstance().gui.setScreen(new CreditsAndAttributionScreen(Minecraft.getInstance().gui.screen()))));

            HANDLERS.forEach(handler -> handler.accept(menuBar));

            menuBar.update();
        });
    }

    private static void replaceAction(MenuItem item, Runnable action) {
        switch (item) {
            case Option option -> {
                option.setAction(action);
            }
            case NativeMenuItem nativeItem -> {
                Proxy proxy = nativeItem.getNative();
                proxy.send("setAction:", RuntimeUtils.sel(Option.ACTION_SELECTOR));
                proxy.send("setTarget:", Option.action(action));
            }
            default -> {
                LOGGER.warn("Unexpected menu item {}", item);
            }
        }
    }
}
