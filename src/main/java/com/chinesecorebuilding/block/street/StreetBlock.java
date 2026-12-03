package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.CustomBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Directional;
import com.chinesecorebuilding.block.properties.model.Layered;
import com.chinesecorebuilding.block.properties.model.Offset;
import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 街道设施方块基类。
 * <p>
 * 统一封装道路常见方块共有的基础能力：
 * <ul>
 *   <li>{@link Directional} — 水平 4 方向朝向，放置时面向玩家</li>
 *   <li>{@link Layered} — CUTOUT 渲染层，支持镂空/透明区域</li>
 *   <li>{@link Offset} — 渲染偏移，默认零偏移，子类按需覆写</li>
 * </ul>
 * </p>
 * <p>
 * 子类无需重复编写 Directional 和 Layered 的样板代码，
 * 仅需关注各自语义特化的功能。
 * </p>
 * <p>
 * 使用方式：
 * <pre>
 * // 无特殊功能的街道方块（如盲道、马路牙子）
 * public class CurbBlock extends StreetBlock {
 *     public CurbBlock(Settings settings) { super(settings); }
 * }
 *
 * // 需要自定义偏移的方块（如公交站顶棚）
 * public class BusStopRoofBlock extends StreetBlock {
 *     &#64;Override
 *     public float[] getOffset(BlockState state) { ... }
 * }
 * </pre>
 * </p>
 *
 * @see Directional
 * @see Layered
 * @see Offset
 */
public class StreetBlock extends CustomBlock implements Directional, Layered, Offset {

    /**
     * 朝向形状缓存键：(预设形状, 水平朝向)。
     * 旋转后的最终 VoxelShape 只依赖这两项，与方块状态的其他属性无关。
     */
    private record FacingShapeKey(ShapePreset preset, Direction facing) {
    }

    /**
     * 朝向形状全局缓存：按 (预设, 朝向) 缓存旋转后的最终体素形状，全局仅首次查询执行旋转/转体素。
     * 街道设施仅含 FACING 一个状态属性，条目数 = 预设数 × 4，内存可忽略。
     */
    private static final Map<FacingShapeKey, VoxelShape> FACING_SHAPE_CACHE = new ConcurrentHashMap<>();

    /** 零偏移向量常量，供无偏移场景直接返回（避免逐查询分配新数组）。 */
    protected static final float[] ZERO_OFFSET = new float[]{0, 0, 0};

    /**
     * 构建按朝向索引的偏移量查找表（索引 = {@link Direction#ordinal()}）。
     * <p>
     * 统一映射规则：偏移量 zOffset 作用于模型自身坐标系的 Z 轴后方，随 {@code FACING}
     * 旋转到对应世界轴向（SOUTH 为 +Z、NORTH 为 -Z、EAST 为 -X、WEST 为 +X），
     * 与客户端 {@code RotationBakedModel} / {@code OffsetDecorator} 的变换顺序一致。
     * DOWN / UP 不是水平朝向，永远不会出现，统一填零偏移。
     * </p>
     * <p>
     * 返回的表在子类静态初始化时一次性构建，运行时按索引 O(1) 读取，杜绝逐查询分配新数组。
     * </p>
     *
     * @param zOffset 模型自身 Z 轴后方的偏移量（单位：格，通常为负值）
     * @return 6 元素查找表（按 Direction.ordinal() 索引）
     */
    protected static float[][] buildFacingOffsetTable(float zOffset) {
        return new float[][]{
                ZERO_OFFSET,               // DOWN（未使用）
                ZERO_OFFSET,               // UP（未使用）
                new float[]{0, 0, -zOffset}, // NORTH
                new float[]{0, 0, zOffset},  // SOUTH
                new float[]{zOffset, 0, 0},  // WEST
                new float[]{-zOffset, 0, 0}  // EAST
        };
    }

    /**
     * 构造函数，初始化默认朝向。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetBlock(Settings settings) {
        super(settings);
        setDefaultState(initDirection(getDefaultState()));
    }

    /**
     * 向状态管理器注册 FACING 属性。
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        Directional.super.appendProperties(builder);
    }

    /**
     * 返回完整方块的 outline 形状。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return fullCube
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.fullCube();
    }

    /**
     * 按当前朝向旋转预设形状，得到与渲染同步的体素形状。
     * <p>
     * 非轴对称预设（如竖直活板门）的默认姿态只有一种朝向，
     * 而渲染期 {@code RotationBakedModel} 会按 {@code FACING} 绕 Y 轴旋转模型。
     * 为使碰撞箱 / 选择箱与渲染位置一致，这里使用与渲染相同的角度
     * （{@code Directional#getRotationAngle}，弧度转度）旋转预设形状。
     * 轴对称预设（台阶、柱、头颅等）旋转后与原形状相同，亦可用本方法统一处理。
     * </p>
     *
     * @param state  当前方块状态（须含 {@code FACING} 属性）
     * @param preset 待旋转的形状预设
     * @return 按当前朝向旋转后的体素形状
     */
    protected VoxelShape getFacingShape(BlockState state, ShapePreset preset) {
        Direction facing = state.contains(Directional.FACING) ? state.get(Directional.FACING) : Direction.NORTH;
        return FACING_SHAPE_CACHE.computeIfAbsent(new FacingShapeKey(preset, facing),
                key -> key.preset().toShape()
                        // 与 Directional#getRotationAngle(弧度转度) 等价：rotation * 90°，
                        // 直接以度为单位旋转，避免浮点换算误差并保持与渲染旋转一致
                        .rotateY(directionToRotation(key.facing()) * 90.0)
                        .toVoxelShape());
    }

    /**
     * 声明使用 CUTOUT 渲染层，支持镂空/透明区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }
}