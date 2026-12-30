package dev.gdlev.better_screenshots.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class SpriteIconButton extends Button {
    private final ResourceLocation texture;
    private final int iconWidth, iconHeight;

    private SpriteIconButton(Spec spec) {
        super(0, 0, spec.w, spec.h, spec.label, spec.press, DEFAULT_NARRATION);
        texture = spec.texture;
        iconWidth = spec.iw;
        iconHeight = spec.ih;
    }

    @Override
    public void renderString(GuiGraphics g, net.minecraft.client.gui.Font font, int color) {
        g.blit(texture, getX() + (width-iconWidth)/2, getY() + (height-iconHeight)/2,
            0f, 0f, iconWidth, iconHeight, iconWidth, iconHeight);
    }

    public static Spec builder(Component label, OnPress press, boolean iconOnly) {
        return new Spec(label, press);
    }

    public static final class Spec {
        private final Component label;
        private final OnPress press;
        private int w,h,iw,ih;
        private ResourceLocation texture;
        Spec(Component label, OnPress press) { this.label=label; this.press=press; }
        public Spec size(int width,int height) { w=width; h=height; return this; }
        public Spec sprite(ResourceLocation id,int width,int height) {
            texture = new ResourceLocation(id.getNamespace(), "textures/gui/sprites/"+id.getPath()+".png");
            iw=width; ih=height; return this;
        }
        public SpriteIconButton build() { return new SpriteIconButton(this); }
    }
}
