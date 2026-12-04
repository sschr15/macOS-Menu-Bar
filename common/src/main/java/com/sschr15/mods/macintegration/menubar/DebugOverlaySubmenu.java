/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.menubar;

import ca.weblite.objc.NSObject;
import ca.weblite.objc.Proxy;
import ca.weblite.objc.annotations.Msg;
import com.sschr15.mods.macintegration.menubar.objc.Option;
import com.sschr15.mods.macintegration.menubar.objc.Separator;
import com.sschr15.mods.macintegration.menubar.objc.StateValue;
import com.sschr15.mods.macintegration.menubar.objc.Submenu;
import it.unimi.dsi.fastutil.floats.FloatComparators;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.*;

public class DebugOverlaySubmenu {
    static class MenuItemTarget extends NSObject {
        final Identifier id;
        final DebugScreenEntry item;
        MenuItemTarget(Identifier id, DebugScreenEntry item) {
            super("NSObject");
            this.id = id;
            this.item = item;
        }

        @Msg(selector = "validateMenuItem:", signature = "B@:@")
        public boolean validateMenuItem(Proxy menuItem) {
            return item.isAllowed(Minecraft.getInstance().showOnlyReducedInfo());
        }

        @Msg(selector = "toggleOption:", signature = Option.ACTION_SIGNATURE)
        public void toggleOption(Proxy menuItem) {
            Minecraft.getInstance().debugEntries.toggleStatus(id);
        }
    }

    static class Profile extends NSObject {
        final DebugScreenProfile profile;
        final Collection<Option> options;

        Profile(DebugScreenProfile profile, Collection<Option> options) {
            super("NSObject");
            this.profile = profile;
            this.options = options;
        }

        @Msg(selector = "set:", signature = Option.ACTION_SIGNATURE)
        public void set(Proxy menuItem) {
            options.forEach(o -> o.setState(false));
            Minecraft.getInstance().debugEntries.loadProfile(profile);
            menuItem.send("setState:", StateValue.ON);
        }

        @Msg(selector = "validateMenuItem:", signature = "B@:@")
        public boolean validateMenuItem(Proxy menuItem) {
            return true;
        }
    }

    // stolen from minecraft
    private static final Comparator<Map.Entry<Identifier, DebugScreenEntry>> COMPARATOR = (o1, o2) -> {
        int byCategory = FloatComparators.NATURAL_COMPARATOR.compare(o1.getValue().category().sortKey(), o2.getValue().category().sortKey());
        return byCategory != 0 ? byCategory : o1.getKey().compareTo(o2.getKey());
    };

    private static DebugOverlaySubmenu instance;
    private final Submenu overlayMenu;
    private final Map<Identifier, Option> renderers = new HashMap<>();
    private final Map<DebugScreenProfile, Option> profiles = new EnumMap<>(DebugScreenProfile.class); 

    public DebugOverlaySubmenu(Submenu debugMenu) {
        overlayMenu = Submenu.of(Component.translatable("debug.options.category.renderer"));
        debugMenu.add(overlayMenu);

        instance = this;

        overlayMenu.add(Option.sectionHeader(Component.translatable("macintegration.debug.set_profile")));
        for (DebugScreenProfile entry : DebugScreenEntries.PROFILES.keySet()) {
            Option option = Option.of(Component.translatable(entry.translationKey()), "set:", "");
            option.setTarget(new Profile(entry, profiles.values()));
            overlayMenu.add(option);
            profiles.put(entry, option);
        }

        overlayMenu.add(Separator.of());

        List<Map.Entry<Identifier, DebugScreenEntry>> all = new ArrayList<>(DebugScreenEntries.allEntries().entrySet());
        all.sort(COMPARATOR);

        for (Map.Entry<Identifier, DebugScreenEntry> entry : all) {
            String name = entry.getKey().getPath();
            DebugScreenEntry item = entry.getValue();
            MenuItemTarget checker = new MenuItemTarget(entry.getKey(), item);
            Option option = Option.of(Component.literal(name), "toggleOption:", "");
            option.setTarget(checker);
            overlayMenu.add(option);
            renderers.put(entry.getKey(), option);
        }
    }

    public void updateOption(Identifier id, DebugScreenEntryStatus status) {
        if (!renderers.containsKey(id)) return;
        renderers.get(id).setState(switch (status) {
            case ALWAYS_ON -> StateValue.ON;
            case IN_OVERLAY -> StateValue.MIXED;
            case NEVER -> StateValue.OFF;
        });
    }

    public void setProfile(DebugScreenProfile profile) {
        profiles.values().forEach(o -> o.setState(false));
        if (profile != null) {
            profiles.get(profile).setState(true);
        }
    }

    public static DebugOverlaySubmenu getInstance() {
        return instance;
    }
}
