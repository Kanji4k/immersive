package com.example.ivlite;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ImmersiveLiteClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ParticleDirector.tick(mc);
            GradeOverlay.tick(mc);
        });

        HudElementRegistry.addFirst(
                Identifier.fromNamespaceAndPath("immersivelite", "grade"),
                GradeOverlay::render);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("ivlite")
                .then(ClientCommandManager.literal("preset")
                    .then(ClientCommandManager.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> {
                            for (String s : new String[]{"vanilla_plus", "immersive", "cinematic", "insane"}) b.suggest(s);
                            return b.buildFuture();
                        })
                        .executes(ctx -> {
                            String n = StringArgumentType.getString(ctx, "name");
                            Config.get().applyPreset(n);
                            ctx.getSource().sendFeedback(Component.literal("Immersive Lite preset: " + n));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("particles").executes(ctx -> {
                    Config c = Config.get(); c.particles = !c.particles; Config.save();
                    ctx.getSource().sendFeedback(Component.literal("Particles: " + c.particles));
                    return 1;
                }))
                .then(ClientCommandManager.literal("grading").executes(ctx -> {
                    Config c = Config.get(); c.grading = !c.grading; Config.save();
                    ctx.getSource().sendFeedback(Component.literal("Colour grading: " + c.grading));
                    return 1;
                }))
                .then(ClientCommandManager.literal("intensity")
                    .then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(0f, 2f)).executes(ctx -> {
                        Config.get().intensity = FloatArgumentType.getFloat(ctx, "value"); Config.save();
                        ctx.getSource().sendFeedback(Component.literal("Intensity: " + Config.get().intensity));
                        return 1;
                    })))
                .then(ClientCommandManager.literal("rate")
                    .then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(0f, 3f)).executes(ctx -> {
                        Config.get().particleRate = FloatArgumentType.getFloat(ctx, "value"); Config.save();
                        ctx.getSource().sendFeedback(Component.literal("Particle rate: " + Config.get().particleRate));
                        return 1;
                    })))));
    }
}
