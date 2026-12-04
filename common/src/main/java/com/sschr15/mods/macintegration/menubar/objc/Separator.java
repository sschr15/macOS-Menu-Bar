/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar.objc;

import ca.weblite.objc.Client;
import ca.weblite.objc.Proxy;

public final class Separator extends MenuItem {
    public Separator() {
        super(Client.getInstance(), Client.getInstance().sendProxy("NSMenuItem", "separatorItem"));
    }

    public static Separator of() {
        return new Separator();
    }
}
