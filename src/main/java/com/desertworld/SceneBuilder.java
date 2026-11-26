package com.desertworld;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class SceneBuilder {
    private final ServerWorld w;
    static final int G = 63; // ground (top sand block)

    public SceneBuilder(ServerWorld w) { this.w = w; }

    // ---------- helpers ----------
    void set(int x, int y, int z, BlockState s) { w.setBlockState(new BlockPos(x, y, z), s, Block.NOTIFY_LISTENERS); }
    void set(int x, int y, int z, Block b) { set(x, y, z, b.getDefaultState()); }

    static double hash(int x, int z, int s) {
        long h = x * 374761393L + z * 668265263L + s * 1442695041L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= (h >>> 16);
        return (h & 0xFFFFL) / 65535.0;
    }

    static double noise(double x, double z, int cell) {
        double fx = x / cell, fz = z / cell;
        int ix = (int) Math.floor(fx), iz = (int) Math.floor(fz);
        double tx = fx - ix, tz = fz - iz;
        tx = tx * tx * (3 - 2 * tx);
        tz = tz * tz * (3 - 2 * tz);
        double a = hash(ix, iz, 1), b = hash(ix + 1, iz, 1), c = hash(ix, iz + 1, 1), d = hash(ix + 1, iz + 1, 1);
        return a + (b - a) * tx + (c - a) * tz + (a - b - c + d) * tx * tz;
    }

    static double cone(int x, int z, int cx, int cz, double r, double h) {
        double d = Math.hypot(x - cx, z - cz);
        if (d >= r) return 0;
        return h * Math.pow(1 - d / r, 1.25);
    }

    static boolean plateau(int x, int z) { return Math.abs(x) <= 32 && z <= -38 && z >= -64; }

    static int mountainH(int x, int z) {
        if (plateau(x, z)) return 20;
        double h = Math.max(cone(x, z, -42, -55, 48, 58),
                Math.max(cone(x, z, 44, -58, 42, 82), cone(x, z, 0, -100, 55, 75)));
        if (h <= 0) return 0;
        h += (noise(x, z, 8) - 0.5) * 8 + (noise(x, z, 3) - 0.5) * 3;
        return (int) Math.max(0, h);
    }

    // ---------- build ----------
    public void build() {
        plaza();
        mountain();
        stairs();
        palace();
        market();
        trail();
        trees();
        island();
        w.setSpawnPos(new BlockPos(0, G + 1, 56), 180.0f);
    }

    void plaza() {
        for (int x = -70; x <= 70; x++)
            for (int z = -16; z <= 75; z++)
                if (noise(x, z, 10) < 0.38) set(x, G, z, Blocks.SANDSTONE);
    }

    void mountain() {
        for (int x = -95; x <= 95; x++) {
            for (int z = -145; z <= -16; z++) {
                int h = mountainH(x, z);
                if (h <= 0) continue;
                for (int i = 1; i <= h; i++) set(x, G + i, z, mountainBlock(x, G + i, z, i, h));
            }
        }
    }

    Block mountainBlock(int x, int y, int z, int i, int h) {
        double r = hash(x * 7 + y, z * 13 + y, 5);
        if (plateau(x, z) && i == h) return Blocks.SMOOTH_SANDSTONE;
        if (i <= 7 && r < 0.55) return Blocks.SANDSTONE;
        if (x < -20 && i <= 26 && r < 0.5) return Blocks.SANDSTONE;
        if (r < 0.2) return Blocks.ANDESITE;
        return Blocks.STONE;
    }

    void stairs() {
        BlockState st = Blocks.SANDSTONE_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH);
        for (int i = 0; i <= 19; i++) {
            int z = -19 - i, top = G + 1 + i;
            for (int x = -5; x <= 5; x++) {
                for (int y = G + 1; y < top; y++) set(x, y, z, Blocks.SANDSTONE);
                set(x, top, z, st);
            }
            set(-6, top + 1, z, Blocks.SANDSTONE_WALL);
            set(6, top + 1, z, Blocks.SANDSTONE_WALL);
        }
        int[] pz = {-23, -29, -35};
        int[] px = {-9, 8};
        for (int zz : pz) {
            int stairY = G + 1 + (-19 - zz);
            for (int bx : px)
                for (int dx = 0; dx <= 1; dx++)
                    for (int dz = 0; dz <= 1; dz++)
                        for (int y = G + 1; y <= stairY + 12; y++)
                            set(bx + dx, y, zz + dz, Blocks.CUT_SANDSTONE);
        }
    }

    void palace() {
        int y0 = G + 21, zf = -44, zb = -58;
        for (int x = -16; x <= 16; x++) {
            int ax = Math.abs(x);
            int hgt = ax <= 6 ? 38 : (ax <= 11 ? 28 : 22);
            for (int z = zb; z <= zf; z++) {
                for (int ry = 0; ry < hgt; ry++) {
                    BlockState s = Blocks.SMOOTH_SANDSTONE.getDefaultState();
                    if (z == zf) {
                        int m = Math.floorMod(x, 4);
                        if (ax == 16) s = Blocks.POLISHED_ANDESITE.getDefaultState();
                        else if (m == 0) s = (ry % 8 == 7 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE).getDefaultState();
                        else if (m == 2 && ry >= 3 && ry % 10 >= 3 && ry % 10 <= 8) s = Blocks.BLUE_STAINED_GLASS.getDefaultState();
                        else if (ry % 10 == 0) s = Blocks.CUT_SANDSTONE.getDefaultState();
                    }
                    if (ax <= 2 && ry <= 8 && z >= zf - 4 && !(ax == 2 && ry == 8)) s = Blocks.AIR.getDefaultState();
                    set(x, y0 + ry, z, s);
                }
                set(x, y0 + hgt, z, Blocks.SMOOTH_SANDSTONE_SLAB);
            }
            if (Math.floorMod(x, 2) == 0) set(x, y0 + hgt + 1, zf, Blocks.SANDSTONE_WALL);
        }
    }

    void stall(int x, int z) {
        for (int dx = 0; dx <= 4; dx++)
            for (int dz = 0; dz <= 4; dz++) {
                set(x + dx, G, z + dz, ((dx + dz) % 2 == 0) ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
                set(x + dx, G + 4, z + dz, Blocks.SPRUCE_SLAB);
            }
        int[][] posts = {{0, 0}, {4, 0}, {0, 4}, {4, 4}};
        for (int[] p : posts)
            for (int y = G + 1; y <= G + 3; y++) set(x + p[0], y, z + p[1], Blocks.SPRUCE_FENCE);
        for (int dx = 1; dx <= 3; dx++) {
            set(x + dx, G + 1, z + 4, Blocks.SANDSTONE_SLAB);
            set(x + dx, G + 1, z, Blocks.SMOOTH_SANDSTONE);
            set(x + dx, G + 2, z, Blocks.SMOOTH_SANDSTONE);
            set(x + dx, G + 3, z + 4, Blocks.TERRACOTTA);
        }
    }

    void market() {
        for (int side = -1; side <= 1; side += 2)
            for (int gx = 0; gx < 4; gx++)
                for (int gz = 0; gz < 7; gz++) {
                    if (hash(gx * side, gz, 31) < 0.3) continue;
                    int x = side > 0 ? 16 + gx * 9 : -20 - gx * 9;
                    int z = 48 - gz * 9;
                    stall(x + (int) (hash(gx, gz, 32) * 3), z);
                }
    }

    void trail() {
        for (int t = 0; t <= 75; t++) {
            double f = t / 75.0;
            int x = (int) Math.round(26 - 15 * f), z = (int) Math.round(60 - 76 * f);
            set(x, G, z, Blocks.TERRACOTTA);
            set(x + 1, G, z, Blocks.TERRACOTTA);
        }
    }

    void tree(int x, int baseY, int z, int h, int lean) {
        int cx = x;
        for (int i = 0; i < h; i++) {
            cx = x + (lean * i) / 3;
            set(cx, baseY + 1 + i, z, Blocks.DARK_OAK_LOG);
        }
        int top = baseY + h;
        BlockState leaf = Blocks.DARK_OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
        int R = 5 + (int) (hash(x, z, 9) * 3);
        for (int k = 1; k <= 3; k++) {
            set(cx + k, top, z, Blocks.DARK_OAK_LOG);
            set(cx - k, top, z, Blocks.DARK_OAK_LOG);
        }
        for (int dx = -R; dx <= R; dx++)
            for (int dz = -R; dz <= R; dz++) {
                int d2 = dx * dx + dz * dz;
                double n = hash(cx + dx, z + dz, 3) * 0.8;
                if (d2 <= R * R - n * R * 2) {
                    set(cx + dx, top + 1, z + dz, leaf);
                    if (d2 <= (R - 2) * (R - 2)) set(cx + dx, top + 2, z + dz, leaf);
                    if (d2 > (R - 2) * (R - 2) && n > 0.4) set(cx + dx, top, z + dz, leaf);
                }
            }
    }

    void trees() {
        for (int i = 0; i < 18; i++) {
            int side = (i % 2 == 0) ? -1 : 1;
            int x = side * (14 + (int) (hash(i, 1, 21) * 30));
            int z = (int) (55 - hash(i, 2, 22) * 75);
            int lean = hash(i, 4, 24) > 0.5 ? 1 : -1;
            tree(x, G, z, 6 + (int) (hash(i, 3, 23) * 4), lean);
        }
        tree(44, G + mountainH(44, -58), -58, 5, 1);
    }

    void island() {
        int cx = -72, cy = 118, cz = -12;
        for (int dx = -16; dx <= 16; dx++)
            for (int dz = -16; dz <= 16; dz++)
                for (int dy = -6; dy <= 3; dy++) {
                    double d = (dx * dx) / 256.0 + (dz * dz) / 256.0 + (dy * dy) / (dy < 0 ? 36.0 : 9.0);
                    d += (hash(cx + dx, cz + dz, 41) - 0.5) * 0.3;
                    if (d <= 1) set(cx + dx, cy + dy, cz + dz,
                            hash(dx + dy * 5, dz, 42) < 0.35 ? Blocks.COARSE_DIRT : Blocks.DIRT);
                }
    }
}
