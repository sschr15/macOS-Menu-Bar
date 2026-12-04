/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.neoforge;

import com.sschr15.mods.macintegration.Platform;
import com.sschr15.mods.macintegration.menubar.objc.Submenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforge.client.gui.ModListScreen;

import java.nio.file.Path;
import java.util.ServiceConfigurationError;

public class NeoforgePlatform implements Platform {
    public NeoforgePlatform() {
        try {
            FMLLoader.getCurrent();
        } catch (Throwable t) {
            throw new ServiceConfigurationError("NeoforgePlatform cannot load", t);
        }
    }
    @Override
    public void addModsOption(Submenu appMenu) {
        appMenu.option(Component.translatable("fml.menu.mods.title"), "", () -> {
            try {
                Class<?> newScreenClass = Class.forName("net.neoforged.neoforge.client.gui.modlist.ModListScreen");
                Screen screen = (Screen) newScreenClass.getMethod("create", Screen.class).invoke(null, Minecraft.getInstance().screen);
                Minecraft.getInstance().setScreen(screen);
            } catch (Throwable t) {
                LOGGER.warn("cannot show fancy screen, showing less fancy screen", t);
                Minecraft.getInstance().setScreen(new ModListScreen(Minecraft.getInstance().screen));
            }
        });
    }

    @Override
    public String modLoaderInfo() {
        return "NeoForge " + FMLLoader.getCurrent().getVersionInfo().neoForgeVersion() + "\n" +
                "NeoForm " + FMLLoader.getCurrent().getVersionInfo().neoFormVersion();
    }

    @Override
    public Path getConfigPath() {
        return FMLLoader.getCurrent().getGameDir().resolve("config/mac-integration.properties");
    }

    @Override
    public boolean isModLoaded(String mod) {
        if (ModList.get() == null) {
            // too early (mixin), go the hard way
            return FMLLoader.getCurrent().getLoadingModList().getModFiles()
                    .stream()
                    .flatMap(info -> info.getMods().stream())
                    .anyMatch(info -> mod.equals(info.getModId()));
        }
        return ModList.get().isLoaded(mod);
    }
}
