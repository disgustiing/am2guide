package com.example.am2guide;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Открывает гайд по нажатию клавиши (по умолчанию O). */
public class GuideKeyHandler {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        while (AM2Guide.OPEN_KEY.isPressed()) {
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new GuideGui());
            }
        }
    }
}
