/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_1799
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_5250
 *  net.minecraft.class_5537
 *  net.minecraft.class_9276
 *  net.minecraft.class_9334
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.modules.PPTBundlePreview;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5537;
import net.minecraft.class_9276;
import net.minecraft.class_9334;

final class PPTBundlePreviewScreen
extends class_437 {
    private static final int COLUMNS = 9;
    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 8;
    private static final int TITLE_HEIGHT = 22;
    private static final int FOOTER_HEIGHT = 16;
    private static final int PANEL_WIDTH = 178;
    private final PPTBundlePreview owner;
    private final class_437 parent;
    private final List<class_1799> items;
    private class_1799 hoveredStack = class_1799.field_8037;

    PPTBundlePreviewScreen(PPTBundlePreview owner, class_1799 bundle, class_437 parent) {
        super((class_2561)class_2561.method_43470((String)"Bundle Contents"));
        this.owner = owner;
        this.parent = parent;
        this.items = PPTBundlePreviewScreen.readContents(bundle);
    }

    private static List<class_1799> readContents(class_1799 bundle) {
        class_9276 contents = (class_9276)bundle.method_58694(class_9334.field_49650);
        if (contents == null || contents.method_57429()) {
            return List.of();
        }
        ArrayList result = new ArrayList(contents.method_57426());
        contents.method_59707().map(class_1799::method_7972).forEach(result::add);
        return List.copyOf(result);
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        int rows = Math.max(1, (this.items.size() + 9 - 1) / 9);
        int panelHeight = 38 + rows * 18 + 16;
        int left = (this.field_22789 - 178) / 2;
        int top = (this.field_22790 - panelHeight) / 2;
        context.method_25294(left, top, left + 178, top + panelHeight, -535818224);
        context.method_25294(left, top, left + 178, top + 2, -11141206);
        context.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, top + 8, -1);
        this.hoveredStack = class_1799.field_8037;
        int gridTop = top + 8 + 22;
        if (this.items.isEmpty()) {
            context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)"Bundle is empty").method_27692(class_124.field_1080), this.field_22789 / 2, gridTop + 5, -5592406);
        } else {
            for (int index = 0; index < this.items.size(); ++index) {
                int x = left + 8 + index % 9 * 18;
                int y = gridTop + index / 9 * 18;
                class_1799 stack = this.items.get(index);
                context.method_25294(x, y, x + 18, y + 18, -7631989);
                context.method_25294(x + 1, y + 1, x + 17, y + 17, -13158601);
                context.method_51427(stack, x + 1, y + 1);
                context.method_51431(this.field_22793, stack, x + 1, y + 1);
                if (mouseX < x || mouseX >= x + 18 || mouseY < y || mouseY >= y + 18) continue;
                context.method_25294(x, y, x + 18, y + 18, 0x66FFFFFF);
                this.hoveredStack = stack;
            }
        }
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)("Press " + this.owner.activeKeyLabel() + " on a nested Bundle")).method_27692(class_124.field_1063), this.field_22789 / 2, top + panelHeight - 16 + 3, -8947849);
        super.method_25394(context, mouseX, mouseY, delta);
        if (!this.hoveredStack.method_7960()) {
            ArrayList<class_5250> tooltip = new ArrayList<class_5250>(class_437.method_25408((class_310)this.field_22787, (class_1799)this.hoveredStack));
            if (this.hoveredStack.method_7909() instanceof class_5537) {
                tooltip.add(class_2561.method_43470((String)("Press " + this.owner.activeKeyLabel() + " to open")).method_27692(class_124.field_1080));
            }
            context.method_51434(this.field_22793, tooltip, mouseX, mouseY);
        }
    }

    boolean openHoveredBundle() {
        if (!(this.hoveredStack.method_7909() instanceof class_5537) || this.field_22787 == null) {
            return false;
        }
        this.field_22787.method_1507((class_437)new PPTBundlePreviewScreen(this.owner, this.hoveredStack, this));
        return true;
    }

    public void method_25419() {
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        }
    }

    public boolean method_25421() {
        return false;
    }
}

