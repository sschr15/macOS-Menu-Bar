/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar.objc;

import ca.weblite.objc.Client;
import ca.weblite.objc.Proxy;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class MenuBar {
    private static final Logger LOGGER = LoggerFactory.getLogger(MenuBar.class);

    public enum PredefinedMenu {
        APP,
        WINDOW,
        HELP,
    }

    private static boolean firstInit = true;

    private final Client client = Client.getInstance();
    private final Proxy app = client.sendProxy("NSApplication", "sharedApplication");
    private final Proxy menuBar;
    private final List<Submenu> children = new ArrayList<>();
    private final Map<PredefinedMenu, Submenu> builtinMenus = new EnumMap<>(PredefinedMenu.class);

    private int index = 1;

    public MenuBar() {
        Object menuBar = app.send("mainMenu");
        if (menuBar == null || menuBar.equals(0L)) {
            LOGGER.warn("SDL menu wasn't found, falling back to custom menus");
            this.menuBar = client.sendProxy("NSMenu", "alloc").sendProxy("initWithTitle:", "");
            app.send("setMainMenu:", this.menuBar);
            initFromEmpty();
        } else {
            this.menuBar = (Proxy) menuBar;
            initFromSdl();
        }
        firstInit = false;
    }

    public Submenu menu(Component title) {
        Proxy item = client.sendProxy("NSMenuItem", "alloc");
        item.send("initWithTitle:action:keyEquivalent:", title.getString(), null, "");
        Proxy menu = client.sendProxy("NSMenu", "alloc");
        menu.send("setTitle:", title.getString());
        item.send("setSubmenu:", menu);
        int i = index++;
        menuBar.send("insertItem:atIndex:", item, i);
        Submenu submenu = new Submenu(client, menu, item, false);
        submenu.setComponent(title);
        children.add(i, submenu);
        return submenu;
    }

    public Submenu menu(PredefinedMenu predefinedMenu) {
        return builtinMenus.get(predefinedMenu);
    }

    private void initFromEmpty() {
        builtinMenus.put(PredefinedMenu.APP, menu(Component.empty()));
        builtinMenus.put(PredefinedMenu.WINDOW, window());
        builtinMenus.put(PredefinedMenu.HELP, help());
    }

    private void initFromSdl() {
        int menuCount = menuBar.sendInt("numberOfItems");
        for (int i = 0; i < menuCount; i++) {
            Proxy submenuItem = menuBar.sendProxy("itemAtIndex:", i);
            Proxy submenu = submenuItem.sendProxy("submenu");
            String name = submenuItem.sendProxy("title").sendString("UTF8String");
            Submenu constructed = new Submenu(client, submenu, submenuItem, true);
            switch (name) {
                case "" -> builtinMenus.put(PredefinedMenu.APP, constructed);
                case "Window" -> builtinMenus.put(PredefinedMenu.WINDOW, constructed);
                case null, default -> {
                    if (firstInit) LOGGER.warn("Unexpected extra menu {}", name);
                    else {
                        menuBar.send("removeItemAtIndex:", i--);
                        menuCount--;
                    }
                }
            }
        }
        assert builtinMenus.size() == 2;
        builtinMenus.put(PredefinedMenu.HELP, help());
    }

    private Submenu window() {
        Proxy item = menuBar.sendProxy("addItemWithTitle:action:keyEquivalent:", I18n.get("menubar.window"), null, "");
        Proxy menu = client.sendProxy("NSMenu", "alloc");
        app.send("setWindowsMenu:", menu);
        item.send("setSubmenu:", menu);
        Submenu submenu = new Submenu(client, menu, item, false);
        submenu.setComponent(Component.translatable("menubar.window"));
        children.add(submenu);
        return submenu;
    }

    private Submenu help() {
        Proxy item = menuBar.sendProxy("addItemWithTitle:action:keyEquivalent:", I18n.get("menubar.help"), null, "");
        Proxy menu = client.sendProxy("NSMenu", "alloc");
        app.send("setHelpMenu:", menu);
        item.send("setSubmenu:", menu);
        Submenu submenu = new Submenu(client, menu, item, false);
        submenu.setComponent(Component.translatable("menubar.help"));
        children.add(submenu);
        return submenu;
    }

    public void update() {
        menuBar.send("update");
    }

    @ApiStatus.Internal
    public void refresh() {
        children.forEach(MenuItem::refresh);
        update();
    }
}
