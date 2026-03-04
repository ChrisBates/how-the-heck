package dev.chris.howtheheck;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import dev.chris.howtheheck.client.ClientEvents;

@Mod(value = HowTheHeck.MODID, dist = Dist.CLIENT)
public class HowTheHeckClient {
    public HowTheHeckClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(ClientEvents::onRegisterKeyMappings);
    }
}
