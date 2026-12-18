/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.pptaddon.addon.mixin;

import com.pptaddon.addon.modules.PPTOrder;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_312.class})
public abstract class MouseLockMixin {
    @Inject(method={"method_1612"}, at={@At(value="HEAD")}, cancellable=true)
    private void b(CallbackInfo ci) {
        if (PPTOrder.shouldPreventMouseLock()) {
            ci.cancel();
        }
    }
}

