/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar.objc;

import ca.weblite.objc.Client;
import ca.weblite.objc.Proxy;

public final class NativeMenuItem extends MenuItem {
    NativeMenuItem(Proxy item) {
        super(Client.getInstance(), item);
    }

    public Proxy getNative() {
        return item;
    }

    @Override
    public String toString() {
        try {
            Object title = item.send("title");
            return title instanceof Proxy p ? p.sendString("UTF8String") : title.toString();
        } catch (Exception e) {
            return super.toString();
        }
    }
}
