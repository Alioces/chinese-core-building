package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.shape.ShapeDetail;
import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.shape.BlockShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 应急电话亭方块（emergency_telephone_booth）。
 * <p>
 * 独立街道应急设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 * <p>
 * 碰撞箱与选择框由模型 JSON 自动计算（接入 {@link ShapeProvider} 的
 * {@code ofModel}）：形状解析由 {@code ShapeResolver} 缓存、按状态匹配模型分支
 * 并按朝向旋转后转体素。档位按 {@link ShapeDetail} 独立声明——碰撞箱默认
 * 低频简化（SIMPLE）降低物理开销，选择框保留全频段（FULL）精准框选，
 * 变换顺序与渲染期 {@code RotationBakedModel} 的绕 Y 轴旋转保持一致。
 * </p>
 *
 * @see StreetBlock
 * @see ShapeProvider
 * @see ShapeDetail
 */
public class EmergencyTelephoneBoothBlock extends StreetBlock implements ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public EmergencyTelephoneBoothBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回当前状态下的默认姿态全频形状。
     * <p>
     * 委托模型自动解析器，结果按状态共享缓存，首个查询后零解析开销。
     * 后续旋转 / LOD 派生在形状方法中按需应用。
     * </p>
     *
     * @param state 当前方块状态
     * @return 默认姿态模型形状（不可变缓存实例）
     */
    @Override
    public BlockShape getShape(BlockState state) {
        return MODEL_SHAPE.getShape(state);
    }

    /**
     * 返回选择框形状：全频段几何按当前朝向旋转后转体素。
     * <p>
     * 选择框保留完整模型几何，使框选线框与渲染逐元素一致。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 朝向对齐后的完整模型体素形状
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return toFacingShape(getOutlineLod().apply(getShape(state)), state);
    }

    /**
     * 返回碰撞箱形状：按碰撞档位（默认 SIMPLE）低频简化后旋转转体素。
     * <p>
     * 合并相连细节盒、减少碰撞体数量，降低物理查询开销，
     * 同时保留与渲染一致的朝向位置。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 低频简化且朝向对齐的碰撞体素形状
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return toFacingShape(getCollisionLod().apply(getShape(state)), state);
    }

    /**
     * 将默认姿态形状按当前朝向旋转为世界姿态并转体素。
     * <p>
     * 旋转角度沿用 {@code Directional#getRotationAngle}（弧度）转度，
     * 与客户端 {@code RotationBakedModel} 的旋转量一致，保证
     * 碰撞 / 选择与渲染位置严格对齐。
     * </p>
     *
     * @param shape 默认姿态形状
     * @param state 当前方块状态（须含 FACING 属性）
     * @return 朝向对齐后的体素形状
     */
    private VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        return shape.rotateY(Math.toDegrees(getRotationAngle(state))).toVoxelShape();
    }
}