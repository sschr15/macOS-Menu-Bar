/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar.objc;

import ca.weblite.objc.Client;
import ca.weblite.objc.Proxy;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Submenu extends MenuItem {

    private final Proxy menu;
    private final List<MenuItem> children = new ArrayList<>();

    Submenu(Client client, Proxy menu, Proxy item, boolean isExistingMenu) {
        super(client, item);
        this.menu = menu;

        if (!isExistingMenu) return;

        int itemCount = menu.sendInt("numberOfItems");
        for (int i = 0; i < itemCount; i++) {
            Proxy subItem = menu.sendProxy("itemAtIndex:", i);
            children.add(new NativeMenuItem(subItem));
        }
    }

    public void clear() {
        menu.send("removeAllItems");
    }

    public static Submenu of(Component title) {
        Proxy item = Client.getInstance().sendProxy("NSMenuItem", "alloc").sendProxy("initWithTitle:action:keyEquivalent:", title.getString(), null, "");
        Proxy submenu = Client.getInstance().sendProxy("NSMenu", "alloc");
        item.send("setSubmenu:", submenu);
        Submenu submenu1 = new Submenu(Client.getInstance(), submenu, item, false);
        submenu1.setComponent(title);
        return submenu1;
    }

    public void update() {
        menu.send("update");
    }

    private static String getFromReturn(Object o) {
        return switch (o) {
            case Proxy proxy -> proxy.sendString("UTF8String");
            case String s -> s;
            case null -> "null";
            default -> o.toString();
        };
    }

    public Optional<MenuItem> getByTitle(String title) {
        return children.stream().filter(item -> title.equals(getFromReturn(item.item.send("title")))).findAny()
                .or(() -> Optional.ofNullable(menu.sendProxy("itemWithTitle:", title)).map(NativeMenuItem::new));
    }

    public MenuItem get(int index) {
        return children.get(index);
    }

    public boolean remove(MenuItem item) {
        if (children.remove(item)) {
            menu.send("removeItem:", item.item);
            return true;
        }
        return false;
    }

    public MenuItem remove(int index) {
        MenuItem item = children.remove(index);
        menu.send("removeItem:", item.item);
        return item;
    }

    public void add(MenuItem item) {
        menu.send("addItem:", item.item);
        children.add(item);
    }

    public void insert(int index, MenuItem item) {
        menu.send("insertItem:atIndex:", item.item, index);
        children.add(index, item);
    }

    @Override
    public void refresh() {
        super.refresh();
        children.forEach(MenuItem::refresh);
        update();
    }

    @Override
    public String toString() {
        Object title = item.send("title");
        return title instanceof Proxy p ? p.sendString("UTF8String") : title.toString();
    }
}
