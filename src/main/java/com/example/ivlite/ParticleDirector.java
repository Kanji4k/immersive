package com.example.ivlite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public final class ParticleDirector {
    private static final RandomSource R = RandomSource.create();

    private static boolean is(Holder<Biome> h, ResourceKey<Biome> k) { return h.is(k); }

    public static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null || mc.isPaused()) return;
        Config c = Config.get();
        if (!c.particles || c.particleRate <= 0f) return;

        int tries = Math.round(c.particleRate * 3f);
        long t = level.getDayTime() % 24000L;
        boolean night = t >= 13000 && t <= 23000;

        for (int i = 0; i < tries; i++) {
            double x = p.getX() + (R.nextDouble() - 0.5) * 32;
            double y = p.getY() + R.nextDouble() * 12 - 3;
            double z = p.getZ() + (R.nextDouble() - 0.5) * 32;
            BlockPos pos = BlockPos.containing(x, y, z);
            if (!level.getBlockState(pos).isAir()) continue;
            Holder<Biome> b = level.getBiome(pos);
            boolean sky = level.canSeeSky(pos);

            if (level.dimension() == Level.NETHER) {
                nether(level, b, x, y, z);
            } else if (level.dimension() == Level.END) {
                if (R.nextInt(3) == 0)
                    level.addParticle(ParticleTypes.PORTAL, x, y, z, (R.nextDouble() - .5) * .1, .02, (R.nextDouble() - .5) * .1);
            } else {
                overworld(level, b, x, y, z, night, sky);
            }
        }
    }

    private static void nether(ClientLevel l, Holder<Biome> b, double x, double y, double z) {
        if (is(b, Biomes.CRIMSON_FOREST)) {
            l.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0, -0.01, 0);
        } else if (is(b, Biomes.WARPED_FOREST)) {
            l.addParticle(ParticleTypes.WARPED_SPORE, x, y, z, 0, -0.01, 0);
        } else if (is(b, Biomes.SOUL_SAND_VALLEY)) {
            if (R.nextInt(4) == 0) l.addParticle(ParticleTypes.SOUL, x, y, z, 0, 0.02, 0);
        } else if (is(b, Biomes.BASALT_DELTAS)) {
            l.addParticle(ParticleTypes.WHITE_ASH, x, y, z, 0.02, -0.01, 0.02);
        } else if (R.nextInt(3) == 0) {
            l.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.03, 0);
        }
    }

    private static void overworld(ClientLevel l, Holder<Biome> b, double x, double y, double z, boolean night, boolean sky) {
        if (is(b, Biomes.CHERRY_GROVE)) {
            if (sky) l.addParticle(ParticleTypes.CHERRY_LEAVES, x, y + 4, z, 0, 0, 0);
        } else if (is(b, Biomes.FOREST) || is(b, Biomes.BIRCH_FOREST) || is(b, Biomes.FLOWER_FOREST)) {
            if (night && R.nextInt(2) == 0) l.addParticle(ParticleTypes.FIREFLY, x, y, z, 0, 0, 0);
            else if (!night && R.nextInt(3) == 0)
                l.addParticle(new DustParticleOptions(0xD9E87A, 0.5f), x, y, z, 0.01, 0.005, 0.01); // pollen
        } else if (is(b, Biomes.DARK_FOREST) || is(b, Biomes.SWAMP) || is(b, Biomes.MANGROVE_SWAMP)) {
            if (night && R.nextInt(2) == 0) l.addParticle(ParticleTypes.FIREFLY, x, y, z, 0, 0, 0);
            else if (R.nextInt(3) == 0) l.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0, -0.005, 0);
        } else if (is(b, Biomes.DESERT) || is(b, Biomes.BADLANDS) || is(b, Biomes.ERODED_BADLANDS)
                || is(b, Biomes.WOODED_BADLANDS) || is(b, Biomes.SAVANNA)) {
            if (sky) {
                int col = is(b, Biomes.DESERT) ? 0xE0C27A : (is(b, Biomes.SAVANNA) ? 0xC9B070 : 0xC8683A);
                l.addParticle(new DustParticleOptions(col, 0.6f), x, y, z, 0.12, 0.0, 0.04); // wind-blown sand
            }
        } else if (is(b, Biomes.SNOWY_PLAINS) || is(b, Biomes.SNOWY_TAIGA) || is(b, Biomes.SNOWY_BEACH)
                || is(b, Biomes.GROVE) || is(b, Biomes.SNOWY_SLOPES) || is(b, Biomes.FROZEN_PEAKS)
                || is(b, Biomes.ICE_SPIKES)) {
            if (sky) l.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.06, -0.02, 0.02);
        } else if (is(b, Biomes.MEADOW) || is(b, Biomes.PLAINS) || is(b, Biomes.SUNFLOWER_PLAINS)) {
            if (night && R.nextInt(3) == 0) l.addParticle(ParticleTypes.FIREFLY, x, y, z, 0, 0, 0);
        }
    }
}
