/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar;

import ca.weblite.objc.NSObject;
import ca.weblite.objc.Proxy;
import ca.weblite.objc.annotations.Msg;
import com.demonwav.mcdev.annotations.Translatable;
import com.mojang.blaze3d.platform.InputConstants;
import com.sschr15.mods.macintegration.menubar.mixin.KeyAccessor;
import com.sschr15.mods.macintegration.menubar.mixin.KeyboardHandlerAccessor;
import com.sschr15.mods.macintegration.menubar.objc.MenuBar;
import com.sschr15.mods.macintegration.menubar.objc.Modifiers;
import com.sschr15.mods.macintegration.menubar.objc.Option;
import com.sschr15.mods.macintegration.menubar.objc.Submenu;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.intellij.lang.annotations.MagicConstant;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class DebugMenu extends NSObject {
    public DebugMenu() {
        super("NSObject");
    }

    private static Submenu menu;
    private static Option renderHitboxes;
    private static Option chunkBorders;
    private static Option advancedTooltips;
    private static Option pauseOnLostFocus;
    private static final List<Option> disabledIfReducedInfo = new ArrayList<>();
    private DebugOverlaySubmenu overlaySubmenu;

    public static boolean ready() {
        return menu != null;
    }

    public static void updateRenderHitboxes(boolean state) {
        renderHitboxes.setState(state);
    }

    public static void updateChunkBorders(boolean state) {
        chunkBorders.setState(state);
    }

    public static void updateAdvancedTooltips(boolean state) {
        advancedTooltips.setState(state);
    }

    public static void updatePauseOnLostFocus(boolean state) {
        pauseOnLostFocus.setState(state);
    }

    public static void refresh() {
        menu.update();
    }

    @Msg(selector = "runKey:", signature = Option.ACTION_SIGNATURE)
    public void runKey(Proxy menuItem) {
        int tag = menuItem.sendInt("tag");
        int code = tag & 0xff;
        boolean isScancode = (tag & 0x400) != 0;
        KeyEvent event = new KeyEvent(isScancode ? InputConstants.UNKNOWN.getValue() : code, code, 0);
        ((KeyboardHandlerAccessor) Minecraft.getInstance().keyboardHandler).menubar$runArbitraryRequest(event);
    }

    @Msg(selector = "setGameMode:", signature = Option.ACTION_SIGNATURE)
    public void setGameMode(Proxy menuItem) {
        GameType gameMode = GameType.byId(menuItem.sendInt("tag") & ~0x200);
        if (Minecraft.getInstance().gameMode != null && Minecraft.getInstance().player != null) {
            GameType currentMode = Minecraft.getInstance().gameMode.getPlayerMode();
            if (currentMode != gameMode && GameModeCommand.PERMISSION_CHECK.check(Minecraft.getInstance().player.permissions())) {
                Minecraft.getInstance().player.connection.send(new ServerboundChangeGameModePacket(gameMode));
            }
        }
    }

    @Msg(selector = "validateMenuItem:", signature = "c@:@")
    public boolean validateMenuItem(Proxy menuItem) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false; // if no player, disable everything

        int tag = menuItem.sendInt("tag");
        boolean isReducedInfo = (tag & 0x100) != 0;
        boolean isGameModeSwitcher = (tag & 0x200) != 0;
        if (isReducedInfo) return !player.isReducedDebugInfo();
        if (isGameModeSwitcher) return GameModeCommand.PERMISSION_CHECK.check(Minecraft.getInstance().player.permissions());
        return true;
    }

    private Option option(@Translatable String title, KeyMapping keyMapping) {
        Option option = menu.option(Component.translatable(title), "runKey:", "");
        option.setTarget(this);
        InputConstants.Key key = ((KeyAccessor) keyMapping).macintegration$getKey();
        boolean isScancode = key.getType() == InputConstants.Type.SCANCODE;
        int code = key.getValue() | (isScancode ? 0x400 : 0);
        option.setTag(code);
        return option;
    }

    public void addMenu(MenuBar bar) {
        menu = bar.menu(Component.translatable("menubar.debug"));

        Options o = Minecraft.getInstance().options;
        option("menubar.debug.reload_chunks", o.keyDebugReloadChunk);
        renderHitboxes = option("menubar.debug.show_hitboxes", o.keyDebugShowHitboxes);
        disabledIfReducedInfo.add(option("menubar.debug.copy_location", o.keyDebugCopyLocation));
        option("menubar.debug.clear_chat", o.keyDebugClearChat);
        chunkBorders = option("menubar.debug.chunk_boundaries", o.keyDebugShowChunkBorders);
        advancedTooltips = option("menubar.debug.advanced_tooltips", o.keyDebugShowAdvancedTooltips);
        disabledIfReducedInfo.add(option("menubar.debug.copy_server_data", o.keyDebugCopyRecreateCommand));
        Option serversideData = option("menubar.debug.copy_client_data", o.keyDebugCopyRecreateCommand);
        serversideData.setModifiers(Modifiers.SHIFT);
        serversideData.setAlternate(true);
        disabledIfReducedInfo.add(serversideData);
        pauseOnLostFocus = option("menubar.debug.pause_focus", o.keyDebugFocusPause);
        option("menubar.debug.dump_dynamic_textures", o.keyDebugDumpDynamicTextures);
        option("menubar.debug.reload_resourcepacks", o.keyDebugReloadResourcePacks);

        Submenu gameModeSwitcher = menu.submenu(Component.translatable("menubar.debug.set_game_mode"));
        for (GameType gameMode : GameType.values()) {
            Option option = gameModeSwitcher.option(gameMode.getLongDisplayName(), "setGameMode:", "");
            option.setTarget(this);
            option.setTag(gameMode.getId() | 0x200);
        }

        for (Option option : disabledIfReducedInfo) {
            option.setTag(option.getTag() | 0x100);
        }

        Options options = Minecraft.getInstance().options;
        updatePauseOnLostFocus(options.pauseOnLostFocus);
        updateAdvancedTooltips(options.advancedItemTooltips);

        overlaySubmenu = new DebugOverlaySubmenu(menu);
        Minecraft.getInstance().debugEntries.rebuildCurrentList();
    }
}
