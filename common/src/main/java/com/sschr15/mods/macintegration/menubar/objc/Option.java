/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar.objc;

import ca.weblite.objc.Client;
import ca.weblite.objc.NSObject;
import ca.weblite.objc.Proxy;
import ca.weblite.objc.RuntimeUtils;
import ca.weblite.objc.annotations.Msg;
import com.sun.jna.Pointer;
import net.minecraft.network.chat.Component;

public final class Option extends MenuItem {
    public static final String ACTION_SELECTOR = "performAction:";

    static class Actionable extends NSObject {
        private final Runnable action;

        Actionable(Runnable action) {
            super("NSObject");
            this.action = action;
        }

        @Msg(selector = ACTION_SELECTOR, signature = Option.ACTION_SIGNATURE)
        private void performAction(Proxy ignored) {
            action.run();
        }
    }

    public static final String ACTION_SIGNATURE = "v@:@";
    @SuppressWarnings("FieldCanBeLocal")
    private Object target;

    Option(Client client, Proxy item) {
        super(client, item);
    }

    public Option setModifiers(@Modifiers int modifiers){
        item.send("setKeyEquivalentModifierMask:", modifiers);
        return this;
    }

    public Option setTarget(Object target) {
        item.send("setTarget:", target);
        this.target = target; // prevent garbage collection
        return this;
    }

    public Option setAction(Runnable action) {
        item.send("setAction:", RuntimeUtils.sel("performAction:"));
        item.send("setTarget:", this.target = new Actionable(action));
        return this;
    }

    public static Object action(Runnable action) {
        return new Actionable(action);
    }

    public static Option of(Component title, String action, String keyEquivalent) {
        return of(title, RuntimeUtils.sel(action), keyEquivalent);
    }

    public static Option of(Component title, Pointer action, String keyEquivalent) {
        Proxy item = Client.getInstance().sendProxy("NSMenuItem", "alloc");
        item.send("initWithTitle:action:keyEquivalent:", title.getString(), action, keyEquivalent);
        Option option = new Option(Client.getInstance(), item);
        option.setComponent(title);
        return option;
    }

    public static Option of(Component title, String keyEquivalent, Runnable action) {
        Actionable actionable = new Actionable(action);
        Proxy item = Client.getInstance().sendProxy("NSMenuItem", "alloc");
        item.send("initWithTitle:action:keyEquivalent:", title.getString(), RuntimeUtils.sel("performAction:"), keyEquivalent);
        item.send("setTarget:", actionable);
        Option option = new Option(Client.getInstance(), item);
        option.setComponent(title);
        return option;
    }

    public static Option sectionHeader(Component title) {
        Proxy item = Client.getInstance().sendProxy("NSMenuItem", "sectionHeaderWithTitle:", title.getString());
        Option option = new Option(Client.getInstance(), item);
        option.setComponent(title);
        return option;
    }

    @Override
    public String toString() {
        Object title = item.send("title");
        return title instanceof Proxy p ? p.sendString("UTF8String") : title.toString();
    }
}
