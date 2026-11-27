package com.example.ivlite;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/** Full-screen translucent tint driven by time of day, weather and biome. */
public final class GradeOverlay {
    private static float r = 0, g = 0, b = 0, a = 0; // smoothed current values

    private static float[] acc = new float[4];

    private static void add(int rr, int gg, int bb, float alpha) {
        if (alpha <= 0f) return;
        acc[0] += rr * alpha; acc[1] += gg * alpha; acc[2] += bb * alpha; acc[3] += alpha;
    }

    public static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) { a = Mth.lerp(0.1f, a, 0f); return; }
        acc = new float[4];

        long t = level.getDayTime() % 24000L;
        if (level.dimension() == Level.OVERWORLD) {
            // dawn / dusk warm, night cool
            if (t >= 22000 || t < 1500) add(255, 150, 60, 0.10f);
            else if (t >= 11500 && t < 13500) add(255, 110, 70, 0.12f);
            else if (t >= 13500 && t < 22000) add(20, 30, 90, 0.14f);
            float rain = level.getRainLevel(1.0f);
            if (rain > 0f) add(70, 80, 90, 0.10f * rain);
            float storm = level.getThunderLevel(1.0f);
            if (storm > 0f) add(30, 35, 50, 0.08f * storm);

            Holder<Biome> bm = level.getBiome(mc.player.blockPosition());
            if (bm.is(Biomes.DESERT)) add(255, 200, 100, 0.06f);
            else if (bm.is(Biomes.BADLANDS) || bm.is(Biomes.ERODED_BADLANDS) || bm.is(Biomes.WOODED_BADLANDS)) add(230, 120, 60, 0.06f);
            else if (bm.is(Biomes.SNOWY_PLAINS) || bm.is(Biomes.SNOWY_TAIGA) || bm.is(Biomes.ICE_SPIKES) || bm.is(Biomes.FROZEN_PEAKS)) add(170, 210, 255, 0.05f);
            else if (bm.is(Biomes.FOREST) || bm.is(Biomes.DARK_FOREST) || bm.is(Biomes.BIRCH_FOREST) || bm.is(Biomes.JUNGLE)) add(60, 120, 50, 0.04f);
            else if (bm.is(Biomes.CHERRY_GROVE)) add(255, 170, 200, 0.05f);
            else if (bm.is(Biomes.SWAMP) || bm.is(Biomes.MANGROVE_SWAMP)) add(70, 100, 60, 0.07f);
        } else if (level.dimension() == Level.NETHER) {
            add(200, 40, 20, 0.10f);
        } else if (level.dimension() == Level.END) {
            add(120, 60, 160, 0.10f);
        }

        float scale = Config.get().intensity;
        float ta = Mth.clamp(acc[3] * scale, 0f, 0.35f);
        float tr = 0, tg = 0, tb = 0;
        if (acc[3] > 0f) { tr = acc[0] / acc[3]; tg = acc[1] / acc[3]; tb = acc[2] / acc[3]; }
        // smooth so changes fade in gradually
        r = Mth.lerp(0.02f, r, tr); g = Mth.lerp(0.02f, g, tg); b = Mth.lerp(0.02f, b, tb);
        a = Mth.lerp(0.02f, a, ta);
    }

    public static void render(GuiGraphics gfx, DeltaTracker delta) {
        if (!Config.get().grading || a < 0.005f) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int argb = (Mth.clamp((int) (a * 255f), 0, 255) << 24)
                | (Mth.clamp((int) r, 0, 255) << 16)
                | (Mth.clamp((int) g, 0, 255) << 8)
                | Mth.clamp((int) b, 0, 255);
        gfx.fill(0, 0, w, h, argb);
    }
}
