package com.voidclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;

public final class ClickGuiScreen extends Screen {
    private int tab = 0;
    private int panelX, panelY;
    public ClickGuiScreen() { super(Component.literal("VOID Client")); }

    @Override protected void init() {
        clearWidgets();
        panelX = Math.max(12, (width - 700) / 2);
        panelY = Math.max(12, (height - 440) / 2);
        int sx = panelX + 18, sy = panelY + 94;
        addRenderableWidget(Button.builder(Component.literal("Combat"), b -> { tab=0; rebuild(); }).bounds(sx,sy,120,24).build());
        addRenderableWidget(Button.builder(Component.literal("Visuals"), b -> { tab=1; rebuild(); }).bounds(sx,sy+30,120,24).build());
        addRenderableWidget(Button.builder(Component.literal("Settings"), b -> { tab=2; rebuild(); }).bounds(sx,sy+60,120,24).build());
        rebuildControls();
    }

    private void rebuildControls() {
        // The main module controls are recreated after a tab switch or resize.
        int x = panelX + 170, y = panelY + 110;
        if (tab == 1) {
            addRenderableWidget(Button.builder(toggle("StorageFinder", VOIDClient.SETTINGS.storageEnabled), b -> { VOIDClient.SETTINGS.storageEnabled=!VOIDClient.SETTINGS.storageEnabled; rebuild(); }).bounds(x,y,230,30).build());
            addRenderableWidget(Button.builder(toggle("SpawnerFinder", VOIDClient.SETTINGS.spawnerEnabled), b -> { VOIDClient.SETTINGS.spawnerEnabled=!VOIDClient.SETTINGS.spawnerEnabled; rebuild(); }).bounds(x+250,y,230,30).build());
            addRenderableWidget(Button.builder(Component.literal("Storage color: RED"), b -> cycleStorageColor()).bounds(x,y+48,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Spawner color: AMBER"), b -> cycleSpawnerColor()).bounds(x+250,y+48,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Storage opacity: " + percent(VOIDClient.SETTINGS.storageOpacity)), b -> { VOIDClient.SETTINGS.storageOpacity = next(VOIDClient.SETTINGS.storageOpacity); rebuild(); }).bounds(x,y+88,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Spawner opacity: " + percent(VOIDClient.SETTINGS.spawnerOpacity)), b -> { VOIDClient.SETTINGS.spawnerOpacity = next(VOIDClient.SETTINGS.spawnerOpacity); rebuild(); }).bounds(x+250,y+88,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Scan range: " + VOIDClient.SETTINGS.range + " blocks"), b -> { VOIDClient.SETTINGS.range = VOIDClient.SETTINGS.range >= 64 ? 16 : VOIDClient.SETTINGS.range+8; rebuild(); }).bounds(x,y+128,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Storage mode: " + VOIDClient.SETTINGS.storageMode), b -> { VOIDClient.SETTINGS.storageMode = nextMode(VOIDClient.SETTINGS.storageMode); rebuild(); }).bounds(x,y+168,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Spawner mode: " + VOIDClient.SETTINGS.spawnerMode), b -> { VOIDClient.SETTINGS.spawnerMode = nextMode(VOIDClient.SETTINGS.spawnerMode); rebuild(); }).bounds(x+250,y+168,230,28).build());
        } else if (tab == 2) {
            addRenderableWidget(Button.builder(Component.literal("StorageFinder: " + onOff(VOIDClient.SETTINGS.storageEnabled)), b -> { VOIDClient.SETTINGS.storageEnabled=!VOIDClient.SETTINGS.storageEnabled; rebuild(); }).bounds(x,y,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Chests: " + onOff(VOIDClient.SETTINGS.chests)), b -> { VOIDClient.SETTINGS.chests=!VOIDClient.SETTINGS.chests; rebuild(); }).bounds(x,y+40,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Shulkers: " + onOff(VOIDClient.SETTINGS.shulkers)), b -> { VOIDClient.SETTINGS.shulkers=!VOIDClient.SETTINGS.shulkers; rebuild(); }).bounds(x,y+80,230,28).build());
            addRenderableWidget(Button.builder(Component.literal("Droppers: " + onOff(VOIDClient.SETTINGS.droppers)), b -> { VOIDClient.SETTINGS.droppers=!VOIDClient.SETTINGS.droppers; rebuild(); }).bounds(x,y+120,230,28).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("StorageFinder " + onOff(VOIDClient.SETTINGS.storageEnabled)), b -> { VOIDClient.SETTINGS.storageEnabled=!VOIDClient.SETTINGS.storageEnabled; rebuild(); }).bounds(x,y,230,30).build());
            addRenderableWidget(Button.builder(Component.literal("SpawnerFinder " + onOff(VOIDClient.SETTINGS.spawnerEnabled)), b -> { VOIDClient.SETTINGS.spawnerEnabled=!VOIDClient.SETTINGS.spawnerEnabled; rebuild(); }).bounds(x+250,y,230,30).build());
        }
    }

    private String toggle(String name, boolean enabled) { return name + "  " + onOff(enabled); }
    private String onOff(boolean value) { return value ? "ON" : "OFF"; }
    private String percent(float value) { return Math.round(value*100) + "%"; }
    private float next(float value) { return value >= 1f ? 0.25f : Math.min(1f, value+0.25f); }
    private VOIDClient.Settings.Mode nextMode(VOIDClient.Settings.Mode m) { return VOIDClient.Settings.Mode.values()[(m.ordinal()+1)%3]; }
    private void cycleStorageColor() { var c=VOIDClient.SETTINGS.storageColor; VOIDClient.SETTINGS.storageColor=new VOIDClient.Settings.Color(c.g,c.b,c.r); }
    private void cycleSpawnerColor() { var c=VOIDClient.SETTINGS.spawnerColor; VOIDClient.SETTINGS.spawnerColor=new VOIDClient.Settings.Color(c.g,c.b,c.r); }
    private void rebuild() { clearWidgets(); init(); }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        g.fill(0,0,width,height,0x99000000);
        g.fill(panelX,panelY,panelX+700,panelY+440,0xF0141418);
        g.fill(panelX,panelY,panelX+700,panelY+54,0xFF202026);
        g.fill(panelX,panelY,panelX+5,panelY+440,0xFFE3263D);
        g.drawString(font,"VOID CLIENT",panelX+20,panelY+19,0xFFFFFFFF,false);
        g.drawString(font,"1.21.11  /  FABRIC",panelX+555,panelY+20,0xFFAAAAAA,false);
        g.fill(panelX+150,panelY+70,panelX+151,panelY+420,0xFF38383E);
        g.drawString(font,tab==0?"MODULES":tab==1?"VISUALS":"SETTINGS",panelX+170,panelY+78,0xFFE84A5F,false);
        super.render(g,mouseX,mouseY,delta);
        g.drawString(font,"Right Shift to open  •  VOID Client",panelX+18,panelY+416,0xFF88888F,false);
    }
    @Override public boolean isPauseScreen() { return false; }
}
