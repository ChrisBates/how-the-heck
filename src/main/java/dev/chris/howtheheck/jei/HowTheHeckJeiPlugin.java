package dev.chris.howtheheck.jei;

import dev.chris.howtheheck.HowTheHeck;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

@JeiPlugin
public class HowTheHeckJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(HowTheHeck.MODID, "jei_plugin");

    private static IJeiRuntime jeiRuntime;

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        jeiRuntime = runtime;
        HowTheHeck.LOGGER.info("How The Heck: JEI runtime captured!");
    }

    @Override
    public void onRuntimeUnavailable() {
        jeiRuntime = null;
    }

    public static Optional<IJeiRuntime> getRuntime() {
        return Optional.ofNullable(jeiRuntime);
    }
}
