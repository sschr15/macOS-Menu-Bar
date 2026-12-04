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

import com.sschr15.mods.macintegration.Platform;
import com.sschr15.mods.macintegration.menubar.objc.Option;
import com.sschr15.mods.macintegration.menubar.objc.Submenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.ServiceConfigurationError;

public class FabricPlatform implements Platform {
    public FabricPlatform() {
        try {
            FabricLoader.getInstance();
        } catch (Throwable t) {
            throw new ServiceConfigurationError("FabricPlatform cannot load", t);
        }
    }

    @Override
    public void addModsOption(Submenu appMenu) {
        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            ModMenuOption.init(appMenu);
        }
    }

    @Override
    public String modLoaderInfo() {
        return FabricLoader.getInstance().getModContainer("fabricloader").map(mod -> mod.getMetadata().getName() + " " + mod.getMetadata().getVersion()).orElse("Fabric");
    }

    @Override
    public Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("mac-integration.properties");
    }

    @Override
    public boolean isModLoaded(String mod) {
        return FabricLoader.getInstance().isModLoaded(mod);
    }
}

// separated to avoid potential class loading issues - optional dependencies is hard tm
class ModMenuOption {
    static void init(Submenu appMenu) {
        appMenu.insert(1, Option.of(Component.translatable("modmenu.title"), "", () -> Minecraft.getInstance().gui.setScreen(new ModsScreen(Minecraft.getInstance().gui.screen()))));
    }
}
