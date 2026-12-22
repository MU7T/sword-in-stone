package com.dsh.swordinstone.worldgen;

import java.util.Optional;

import com.dsh.swordinstone.registry.ModBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/**
 * 誓约祭坛遗迹 —— 那把被留在石中的剑所在之处。
 *
 * <p>这里曾经是一座供奉誓约的露天石坛，如今只剩断壁残垣：
 * 六层石阶一路抬升，把剑之底座托到石像胸口的高度（南移 2 格，居中线）；
 * 北面立着一位须发花白、拄剑俯首的老骑士石像 ——
 * 他在暮年把剑留在这里，等后来者来取；四角残柱高低不一，青苔与藤蔓爬满石阶，
 * 南面入口两侧还燃着幽蓝的灵魂营火。
 *
 * <p>整座结构完全由代码生成，没有 {@code .nbt} 模板。相对地面的竖直布局：
 * <pre>
 *   +10 .. +11   老骑士石像的头 / 盔顶（石像位于北侧 dz -4..-2）
 *   +6           剑之底座（has_sword=true，中心 dz=2）
 *   +5           第五层（3×3，中心 dz=2）
 *   +4           第四层（3×3，雕纹）
 *   +3           第三层（5×5）
 *   +2           第二层（7×7，南移 2 格）
 *   +1           第一层（9×9，四角残柱从这一层的顶面起）
 *    0           地台（13×13，切四角）
 *   -4 .. -1     埋地地基
 * </pre>
 * 南侧有一列石阶（dz 6 → 4 → 5 → 4 → 3 → 3）拾级而上；东侧平台环上放着一只战利品箱。
 */
public class SwordTowerStructure extends Structure {
    public static final MapCodec<SwordTowerStructure> CODEC = simpleCodec(SwordTowerStructure::new);

    /** 地台半宽：dx ∈ [-7, 7]。 */
    private static final int HALF_WIDTH = 7;
    /** 北侧延展。 */
    private static final int Z_BACK = 7;
    /** 南侧延展（石阶入口）。 */
    private static final int Z_FRONT = 9;
    /** 地基埋深（相对 groundY）。 */
    private static final int FOUNDATION_BOTTOM = -4;
    /** 包围盒的顶（相对地面）；石像盔顶在 +11 层。 */
    private static final int TOP_OFFSET = 12;
    /** 剑之底座所在的层（相对地面）；经过 6 级阶梯抬升后的高度。 */
    private static final int PEDESTAL_OFFSET = 6;
    /** 剑坛在第 6 层起的中心位置（相对 dz；整体比地台中心南移 2 格，给北侧石像让位）。 */
    private static final int PEDESTAL_DZ = 2;

    public SwordTowerStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int x = chunkPos.getMiddleBlockX();
        int z = chunkPos.getMiddleBlockZ();

        // 不要在生成时读活的高度图（WORLD_SURFACE_WG 还没准备好）；用噪声查询。
        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        LevelHeightAccessor heightAccessor = context.heightAccessor();
        int minY = heightAccessor.getMinBuildHeight() + 1;
        int maxY = heightAccessor.getMaxBuildHeight() - 1;

        int groundY = surfaceY;
        int bottomY = Math.max(groundY + FOUNDATION_BOTTOM, minY);
        int topY = groundY + TOP_OFFSET;
        if (topY > maxY) {
            return Optional.empty();
        }

        BoundingBox box = new BoundingBox(x - HALF_WIDTH, bottomY, z - Z_BACK,
                x + HALF_WIDTH, topY, z + Z_FRONT);
        return Optional.of(new GenerationStub(new BlockPos(x, groundY, z),
                builder -> builder.addPiece(new ShrinePiece(box, groundY))));
    }

    @Override
    public StructureType<?> type() {
        return com.dsh.swordinstone.registry.ModStructures.SWORD_TOWER.get();
    }

    /** 祭坛遗迹本体。 */
    public static class ShrinePiece extends StructurePiece {
        private final int groundWorldY;

        public ShrinePiece(BoundingBox box, int groundWorldY) {
            super(com.dsh.swordinstone.registry.ModStructures.SWORD_TOWER_PIECE.get(), 0, box);
            this.groundWorldY = groundWorldY;
        }

        public ShrinePiece(CompoundTag tag) {
            super(com.dsh.swordinstone.registry.ModStructures.SWORD_TOWER_PIECE.get(), tag);
            this.groundWorldY = tag.getInt("GroundY");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putInt("GroundY", this.groundWorldY);
        }

        private int layer(int offset) {
            return this.groundWorldY + offset;
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager,
                                ChunkGenerator generator, RandomSource random, BoundingBox chunkBox,
                                ChunkPos chunkPos, BlockPos pivot) {
            buildFoundation(level, random, chunkBox);
            buildPlatform(level, random, chunkBox);
            buildTiers(level, random, chunkBox);
            buildStairs(level, chunkBox);
            buildColumns(level, random, chunkBox);
            buildStatue(level, random, chunkBox);
            buildDecor(level, random, chunkBox);
            placePedestal(level, chunkBox);
        }

        // ------------------------------------------------------------ terrain

        /** 埋地地基：外圈石砖/苔石/裂纹混合，内部以普通石头为主，便于融入地形。 */
        private void buildFoundation(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            for (int dy = FOUNDATION_BOTTOM; dy <= -1; dy++) {
                int y = layer(dy);
                for (int dx = -6; dx <= 6; dx++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        boolean edge = Math.abs(dx) == 6 || Math.abs(dz) == 6;
                        BlockState state;
                        if (edge) {
                            int r = random.nextInt(100);
                            state = r < 50 ? Blocks.STONE_BRICKS.defaultBlockState()
                                    : r < 75 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                    : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                        } else {
                            state = random.nextInt(5) == 0
                                    ? Blocks.STONE_BRICKS.defaultBlockState()
                                    : Blocks.STONE.defaultBlockState();
                        }
                        setBlock(level, chunkBox, dx, y, dz, state);
                    }
                }
            }
        }

        /** 地台（dy=0）：13×13 切掉四角，边缘人为缺几块。 */
        private void buildPlatform(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            int y = layer(0);
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (Math.abs(dx) == 6 && Math.abs(dz) == 6) {
                        continue;                                   // 切角 → 八角
                    }
                    if (isRuinedHole(dx, dz)) {
                        continue;                                   // 缺口，露出下层
                    }
                    boolean edge = Math.abs(dx) == 6 || Math.abs(dz) == 6;
                    BlockState state;
                    if (edge) {
                        int r = random.nextInt(100);
                        state = r < 50 ? Blocks.STONE_BRICKS.defaultBlockState()
                                : r < 72 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                                : r < 90 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                : Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
                    } else {
                        state = pickBrick(random);
                    }
                    setBlock(level, chunkBox, dx, y, dz, state);
                }
            }
            // 缺口下方垫一块裂纹石砖（别露成空洞）
            for (int[] h : RUINED_HOLES) {
                setBlock(level, chunkBox, h[0], layer(-1), h[1], Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
            }
        }

        private static final int[][] RUINED_HOLES = {{-6, 2}, {6, -3}, {-4, -6}, {2, 6}};

        private static boolean isRuinedHole(int dx, int dz) {
            for (int[] h : RUINED_HOLES) {
                if (h[0] == dx && h[1] == dz) {
                    return true;
                }
            }
            return false;
        }

        /**
         * 阶梯台：L1（9×9）之上再叠 L2 7×7 → L3 5×5 → L4 3×3 → L5 3×3。
         * 这四层整体向南平移 2 格（中心 dz=2），给北侧石像让位；
         * 剑坛因此被抬到地面 +6 层，正好立在老骑士胸口的高度，成为视觉中心。
         */
        private void buildTiers(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            int y1 = layer(1);
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean ring = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                    BlockState state;
                    if (ring) {
                        int idx = Math.floorMod(dx + dz, 4);
                        if (idx == 0) {
                            state = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
                        } else if (random.nextInt(100) < 25) {
                            state = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                        } else {
                            state = Blocks.STONE_BRICKS.defaultBlockState();
                        }
                    } else {
                        state = pickBrick(random);
                    }
                    setBlock(level, chunkBox, dx, y1, dz, state);
                }
            }

            // L2: 7×7 → dx -3..3, dz -1..5
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -1; dz <= 5; dz++) {
                    setBlock(level, chunkBox, dx, layer(2), dz, pickTier(random));
                }
            }
            // L3: 5×5 → dx -2..2, dz 0..4
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = 0; dz <= 4; dz++) {
                    setBlock(level, chunkBox, dx, layer(3), dz, pickTier(random));
                }
            }
            // L4: 3×3 → dx -1..1, dz 1..3（全雕纹，像剑坛的基座圈）
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 1; dz <= 3; dz++) {
                    setBlock(level, chunkBox, dx, layer(4), dz, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                }
            }
            // L5: 3×3 → dx -1..1, dz 1..3
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 1; dz <= 3; dz++) {
                    setBlock(level, chunkBox, dx, layer(5), dz, random.nextBoolean()
                            ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                            : Blocks.STONE_BRICKS.defaultBlockState());
                }
            }
        }

        /** 阶梯表面的混合：雕纹 / 苔石 / 裂纹 / 石砖。 */
        private BlockState pickTier(RandomSource random) {
            int roll = random.nextInt(100);
            if (roll < 34) {
                return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
            }
            if (roll < 54) {
                return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            }
            if (roll < 79) {
                return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            }
            return Blocks.STONE_BRICKS.defaultBlockState();
        }

        /** 南侧石阶（沿中轴线拾级而上）：一层一弯，直通剑坛。 */
        private void buildStairs(WorldGenLevel level, BoundingBox chunkBox) {
            BlockState stair = Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH);
            for (int dx = -1; dx <= 1; dx++) {
                setBlock(level, chunkBox, dx, layer(0), 6, stair);   // 地面 → L0 地台
                setBlock(level, chunkBox, dx, layer(1), 4, stair);   // L0 → L1
                setBlock(level, chunkBox, dx, layer(2), 5, stair);   // L1 → L2
                setBlock(level, chunkBox, dx, layer(3), 4, stair);   // L2 → L3
                setBlock(level, chunkBox, dx, layer(4), 3, stair);   // L3 → L4
                setBlock(level, chunkBox, dx, layer(5), 3, stair);   // L4 → L5
            }
        }

        // ------------------------------------------------------------ columns

        /** 四角残柱：高度不一，断的断、塌的塌。 */
        private void buildColumns(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            // {dx, dz, 高度（格）, 有没有柱头石板}
            int[][] cols = {
                    {-5, -5, 9, 1},
                    {5, -5, 5, 0},
                    {-5, 5, 7, 1},
                    {5, 5, 3, 0},
            };
            for (int[] c : cols) {
                int dx = c[0], dz = c[1], h = c[2];
                boolean cap = c[3] == 1;
                for (int i = 0; i < h; i++) {
                    int dy = 1 + i;
                    BlockState state;
                    if (i == 0) {
                        state = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
                    } else if (i == h - 1) {
                        state = cap ? Blocks.STONE_BRICKS.defaultBlockState()
                                : Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                    } else {
                        int r = random.nextInt(100);
                        if (r < 25) {
                            state = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                        } else if (r < 48) {
                            state = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                        } else {
                            state = Blocks.STONE_BRICKS.defaultBlockState();
                        }
                    }
                    setBlock(level, chunkBox, dx, layer(dy), dz, state);
                }
                if (cap) {
                    setBlock(level, chunkBox, dx, layer(1 + h), dz,
                            Blocks.STONE_BRICK_SLAB.defaultBlockState());
                }
            }
        }

        // ------------------------------------------------------------ statue

        /**
         * 北侧的老骑士石像：须发花白、低首、双手拄剑，面向南方来客。
         * 立体坐标：x ∈ [-3, 3], z ∈ [-5, -2]；底部从 dy=2（第二级台面）起。
         */
        private void buildStatue(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            // 像座（5×3，平铺在第二级台面顶层 dy=2）
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -4; dz <= -2; dz++) {
                    boolean border = Math.abs(dx) == 2 || dz == -4 || dz == -2;
                    setBlock(level, chunkBox, dx, layer(2), dz, border
                            ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                            : Blocks.POLISHED_ANDESITE.defaultBlockState());
                }
            }

            // 双腿（留出中间的缝）：dy=3..4
            for (int dy = 3; dy <= 4; dy++) {
                for (int dx : new int[]{-2, -1, 1, 2}) {
                    for (int dz = -4; dz <= -3; dz++) {
                        BlockState state = (dz == -3 && random.nextInt(10) < 3)
                                ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                : Blocks.STONE_BRICKS.defaultBlockState();
                        setBlock(level, chunkBox, dx, layer(dy), dz, state);
                    }
                }
            }

            // 下摆 / 腰（dy=5）
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -4; dz <= -3; dz++) {
                    setBlock(level, chunkBox, dx, layer(5), dz,
                            (dx == 0 && dz == -3) ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                                    : Blocks.STONE_BRICKS.defaultBlockState());
                }
            }

            // 躯干 + 两侧垂臂（dy=6..7）
            for (int dy = 6; dy <= 7; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -4; dz <= -3; dz++) {
                        setBlock(level, chunkBox, dx, layer(dy), dz,
                                (dy == 7 && dx == 0 && dz == -3)
                                        ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                        : Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                for (int ax : new int[]{-3, 3}) {
                    for (int dz = -4; dz <= -3; dz++) {
                        setBlock(level, chunkBox, ax, layer(dy), dz,
                                Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                    }
                }
            }

            // 肩（7 宽，dy=8）正面中间是白胡须（方解石）
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -4; dz <= -3; dz++) {
                    BlockState state;
                    if (dz == -3 && Math.abs(dx) <= 1) {
                        state = Blocks.CALCITE.defaultBlockState();
                    } else if (Math.abs(dx) == 3) {
                        state = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
                    } else {
                        state = Blocks.STONE_BRICKS.defaultBlockState();
                    }
                    setBlock(level, chunkBox, dx, layer(8), dz, state);
                }
            }
            setBlock(level, chunkBox, 0, layer(7), -3, Blocks.CALCITE.defaultBlockState());   // 须尖

            // 头（3 宽 × 2 深，dy=9..10）
            for (int dy = 9; dy <= 10; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -4; dz <= -3; dz++) {
                        BlockState state = (dz == -3 && dy == 9)
                                ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                                : Blocks.STONE_BRICKS.defaultBlockState();
                        setBlock(level, chunkBox, dx, layer(dy), dz, state);
                    }
                }
            }
            // 盔脊（dy=11）
            setBlock(level, chunkBox, 0, layer(11), -4, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            setBlock(level, chunkBox, 0, layer(11), -3, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());

            // 像前石剑（双手拄剑）：z=-2 的浮雕
            for (int dy = 3; dy <= 5; dy++) {
                setBlock(level, chunkBox, 0, layer(dy), -2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
            for (int dx = -1; dx <= 1; dx++) {
                setBlock(level, chunkBox, dx, layer(6), -2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
            setBlock(level, chunkBox, 0, layer(7), -2, Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
            setBlock(level, chunkBox, 0, layer(8), -2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());

            // 身后披风（z=-5，dy=6..8）
            for (int dy = 6; dy <= 8; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    setBlock(level, chunkBox, dx, layer(dy), -5,
                            dy == 8 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                                    : Blocks.STONE_BRICKS.defaultBlockState());
                }
            }
        }

        // ------------------------------------------------------------ decor

        private void buildDecor(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
            // 灵魂营火：对称立在 L2 上层两角 (±3, 4)，夹着石阶一路迎向剑坛
            for (int sx : new int[]{-3, 3}) {
                setBlock(level, chunkBox, sx, layer(2), 4, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                setBlock(level, chunkBox, sx, layer(3), 4, Blocks.SOUL_CAMPFIRE.defaultBlockState());
            }

            // 青苔毯：散落在地台外圈（dy=1 为空气位的格子）
            int[][] moss = {{6, 2}, {6, -4}, {-6, 3}, {-6, -2}, {3, 6}, {-2, 6},
                    {4, 6}, {-4, 6}, {6, 0}, {-5, 6}};
            for (int[] m : moss) {
                setBlock(level, chunkBox, m[0], layer(1), m[1], Blocks.MOSS_CARPET.defaultBlockState());
            }

            // 藤蔓：挂在残柱侧面（VineBlock 的方向 = 支撑方块所在方向）
            vine(level, chunkBox, -4, 2, -5, Direction.WEST);
            vine(level, chunkBox, -4, 3, -5, Direction.WEST);
            vine(level, chunkBox, -4, 4, -5, Direction.WEST);
            vine(level, chunkBox, -5, 2, -4, Direction.NORTH);
            vine(level, chunkBox, -5, 3, -4, Direction.NORTH);
            vine(level, chunkBox, -5, 4, -4, Direction.NORTH);
            vine(level, chunkBox, -4, 2, 5, Direction.WEST);
            vine(level, chunkBox, -4, 3, 5, Direction.WEST);
            vine(level, chunkBox, -4, 4, 5, Direction.WEST);
            vine(level, chunkBox, -5, 2, 4, Direction.SOUTH);
            vine(level, chunkBox, -5, 3, 4, Direction.SOUTH);
            vine(level, chunkBox, 5, 3, -4, Direction.NORTH);
            vine(level, chunkBox, 5, 4, -4, Direction.NORTH);

            // 战利品箱：放在东侧平台环上（老战士留下的行囊）
            createChest(level, chunkBox, random, x(5), layer(1), z(3), BuiltInLootTables.SIMPLE_DUNGEON);
        }

        private void vine(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, Direction support) {
            BlockState state = Blocks.VINE.defaultBlockState();
            switch (support) {
                case NORTH -> state = state.setValue(VineBlock.NORTH, true);
                case SOUTH -> state = state.setValue(VineBlock.SOUTH, true);
                case EAST -> state = state.setValue(VineBlock.EAST, true);
                case WEST -> state = state.setValue(VineBlock.WEST, true);
                default -> { }
            }
            setBlock(level, chunkBox, dx, layer(dy), dz, state);
        }

        private void placePedestal(WorldGenLevel level, BoundingBox chunkBox) {
            setBlock(level, chunkBox, 0, layer(PEDESTAL_OFFSET), PEDESTAL_DZ,
                    ModBlocks.SWORD_PEDESTAL.get().defaultBlockState());
        }

        // ------------------------------------------------------------ helpers

        private BlockState pickBrick(RandomSource random) {
            int roll = random.nextInt(100);
            if (roll < 52) {
                return Blocks.STONE_BRICKS.defaultBlockState();
            }
            if (roll < 68) {
                return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            }
            if (roll < 84) {
                return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            }
            if (roll < 94) {
                return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
            }
            return Blocks.STONE_BRICKS.defaultBlockState();
        }

        private int x(int dx) {
            return this.boundingBox.minX() + HALF_WIDTH + dx;
        }

        private int z(int dz) {
            return this.boundingBox.minZ() + Z_BACK + dz;
        }

        private void setBlock(WorldGenLevel level, BoundingBox chunkBox, int dx, int y, int dz,
                              BlockState state) {
            BlockPos pos = new BlockPos(x(dx), y, z(dz));
            if (!chunkBox.isInside(pos)) {
                return;
            }
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
