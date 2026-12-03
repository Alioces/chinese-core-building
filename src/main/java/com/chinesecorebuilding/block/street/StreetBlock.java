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
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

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
        return preset.toShape().rotateY(Math.toDegrees(getRotationAngle(state))).toVoxelShape();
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