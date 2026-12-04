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

package com.sschr15.mods.macintegration.menubar.mixin;

import com.sschr15.mods.macintegration.menubar.DebugOverlaySubmenu;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntryList.class)
public class DebugScreenEntryListMixin {
    @Shadow
    private @Nullable DebugScreenProfile profile;

    @Inject(method = "lambda$rebuildCurrentList$0", at = @At("RETURN"))
    private void updateDebug(boolean isReducedDebugInfo, Identifier key, DebugScreenEntryStatus value, CallbackInfo ci) {
        if (!(DebugOverlaySubmenu.getInstance() instanceof DebugOverlaySubmenu menu)) return;
        menu.updateOption(key, value);
    }

    @Inject(method = "rebuildCurrentList", at = @At("RETURN"))
    private void updateDebugPresets(CallbackInfo ci) {
        if (!(DebugOverlaySubmenu.getInstance() instanceof DebugOverlaySubmenu menu)) return;
        menu.setProfile(profile);
    }
}
