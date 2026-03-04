package dev.chris.howtheheck.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.chris.howtheheck.HowTheHeck;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = HowTheHeck.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class ModClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("hth")
                        .executes(ctx -> {
                            Minecraft.getInstance().execute(() ->
                                    Minecraft.getInstance().setScreen(new HowTheHeckScreen())
                            );
                            return 1;
                        })
                        .then(Commands.literal("ask")
                                .then(Commands.argument("question", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            String question = StringArgumentType.getString(ctx, "question");
                                            Minecraft.getInstance().execute(() -> {
                                                HowTheHeckScreen screen = new HowTheHeckScreen();
                                                screen.setInitialQuestion(question);
                                                Minecraft.getInstance().setScreen(screen);
                                            });
                                            return 1;
                                        })
                                )
                        )
        );
    }
}
