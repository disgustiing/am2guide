package com.example.am2guide;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.relauncher.Side;

/** AM2 Guide — русская выжимка гайда по Ars Magica 2, открывается прямо в игре по клавише. */
@Mod(modid = AM2Guide.MODID, name = "AM2 Guide", version = "1.0.0", acceptedMinecraftVersions = "[1.7.10]")
public class AM2Guide {

    public static final String MODID = "am2guide";
    public static KeyBinding OPEN_KEY;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (FMLCommonHandler.instance()
            .getSide() != Side.CLIENT) return;
        KeyBinding kb = new KeyBinding("key.am2guide.open", Keyboard.KEY_O, "key.categories.am2guide");
        OPEN_KEY = kb;
        ClientRegistry.registerKeyBinding(kb);
        FMLCommonHandler.instance()
            .bus()
            .register(new GuideKeyHandler());
    }
}
