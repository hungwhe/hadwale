/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.pptaddon.addon.mixin;

import com.pptaddon.addon.modules.PPTAutoBuyTotem;
import com.pptaddon.addon.modules.PPTAutoInv;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_465.class})
public abstract class HandledScreenHideMixin {
    @Inject(method={"method_25394"}, at={@At(value="HEAD")}, cancellable=true)
    private void ppt$hideRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (HandledScreenHideMixin.ppt$shouldHide((class_465)this)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_25420"}, at={@At(value="HEAD")}, cancellable=true)
    private void ppt$hideBackground(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (HandledScreenHideMixin.ppt$shouldHide((class_465)this)) {
            ci.cancel();
        }
    }

    private static boolean ppt$shouldHide(class_465<?> screen) {
        return PPTAutoBuyTotem.shouldHideScreen(screen) || PPTAutoInv.shouldHideScreen(screen);
    }
}

