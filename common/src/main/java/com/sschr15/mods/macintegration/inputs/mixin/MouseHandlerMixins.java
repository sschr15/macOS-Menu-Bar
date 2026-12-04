/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.sschr15.mods.macintegration.inputs.mixin;

import com.sschr15.mods.macintegration.inputs.MacosInputs;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixins {
    @Inject(method = "simulateRightClick", at = @At("HEAD"), cancellable = true)
    private void disableCtrlClickIfOpted(MouseButtonInfo info, boolean pressed, CallbackInfoReturnable<MouseButtonInfo> cir) {
        if (MacosInputs.CONTROL_CLICK_IS_RIGHT_CLICK.get()) {
            cir.setReturnValue(info);
        }
    }
}
