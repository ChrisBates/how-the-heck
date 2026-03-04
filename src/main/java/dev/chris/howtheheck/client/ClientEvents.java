package dev.chris.howtheheck.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import dev.chris.howtheheck.HowTheHeck;
import net.neoforged.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = HowTheHeck.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class ClientEvents {
    private static KeyMapping openKey;

    // Called on MOD bus (registered in HowTheHeckClient constructor)
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        openKey = new KeyMapping(
                "key.howtheheck.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "key.categories.howtheheck"
        );
        event.register(openKey);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (openKey != null) {
            while (openKey.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.screen == null) {
                    mc.setScreen(new HowTheHeckScreen());
                }
            }
        }
    }
}
