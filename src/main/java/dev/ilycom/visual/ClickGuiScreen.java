package dev.ilycom.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ClickGuiScreen extends Screen {
    private int y;
    public ClickGuiScreen() { super(Text.literal("Minecraft New Visual")); }

    @Override protected void init() {
        y = Math.max(34, height / 2 - 105);
        int x = width / 2 - 125;
        ModConfig c = ModConfig.INSTANCE;
        addDrawableChild(toggle(x,y,"Crystal ESP",()->c.crystalEsp, v->c.crystalEsp=v)); y+=25;
        addDrawableChild(toggle(x,y,"China Hat",()->c.chinaHat, v->c.chinaHat=v)); y+=25;
        addDrawableChild(toggle(x,y,"ViewModel (settings)",()->c.viewModel, v->c.viewModel=v)); y+=25;
        addDrawableChild(toggle(x,y,"Ghost Self",()->c.ghostSelf, v->c.ghostSelf=v)); y+=31;
        addDrawableChild(ButtonWidget.builder(Text.literal("Crystals: "+c.crystals), b->{c.crystals=c.crystals>=20?1:c.crystals+1;b.setMessage(Text.literal("Crystals: "+c.crystals));c.save();}).dimensions(x,y,250,20).build()); y+=23;
        addDrawableChild(ButtonWidget.builder(Text.literal("Crystal distance: "+c.crystalDistance), b->{c.crystalDistance=c.crystalDistance>=1.2f?0.35f:c.crystalDistance+0.1f;b.setMessage(Text.literal("Crystal distance: "+String.format("%.2f",c.crystalDistance)));c.save();}).dimensions(x,y,250,20).build()); y+=23;
        addDrawableChild(ButtonWidget.builder(Text.literal("Crystal size: "+c.crystalSize), b->{c.crystalSize=c.crystalSize>=0.25f?0.06f:c.crystalSize+0.03f;b.setMessage(Text.literal("Crystal size: "+String.format("%.2f",c.crystalSize)));c.save();}).dimensions(x,y,250,20).build()); y+=23;
        addDrawableChild(ButtonWidget.builder(Text.literal("Hat radius: "+c.hatRadius), b->{c.hatRadius=c.hatRadius>=1.0f?0.3f:c.hatRadius+0.1f;b.setMessage(Text.literal("Hat radius: "+String.format("%.2f",c.hatRadius)));c.save();}).dimensions(x,y,250,20).build()); y+=23;
        addDrawableChild(ButtonWidget.builder(Text.literal("Ghost alpha: "+c.ghostAlpha), b->{c.ghostAlpha=c.ghostAlpha>=1.0f?0.0f:c.ghostAlpha+0.1f;b.setMessage(Text.literal("Ghost alpha: "+String.format("%.1f",c.ghostAlpha)));c.save();}).dimensions(x,y,250,20).build()); y+=25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Save settings"), b->c.save()).dimensions(x,y,120,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b->close()).dimensions(x+130,y,120,20).build());
    }

    private interface Getter { boolean get(); }
    private interface Setter { void set(boolean value); }
    private ButtonWidget toggle(int x,int y,String label,Getter getter,Setter setter) {
        return ButtonWidget.builder(toggleText(label,getter.get()), b->{
            boolean value=!getter.get(); setter.set(value); b.setMessage(toggleText(label,value)); ModConfig.INSTANCE.save();
        }).dimensions(x,y,250,20).build();
    }
    private Text toggleText(String label,boolean enabled) { return Text.literal(label+": "+(enabled?"ON":"OFF")); }

    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta) {
        renderBackground(context,mouseX,mouseY,delta);
        context.drawCenteredTextWithShadow(textRenderer,title,width/2,18,0xFFFFFF);
        super.render(context,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause() { return false; }
}
