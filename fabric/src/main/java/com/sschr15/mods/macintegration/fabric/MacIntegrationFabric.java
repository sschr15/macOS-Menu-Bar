/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.fabric;

import com.sschr15.mods.macintegration.MacIntegration;
import com.sschr15.mods.macintegration.inputs.MacosInputs;
import net.fabricmc.api.ClientModInitializer;

public class MacIntegrationFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MacosInputs.init();
        MacIntegration.loadConfig();
    }
}
