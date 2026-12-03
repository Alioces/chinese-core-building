package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.shape.ShapeDetail;
import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.BlockUtil;
import com.chinesecorebuilding.util.shape.BlockShape;
import com.chinesecorebuilding.util.shape.ShapeLod;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 应急电话亭方块（emergency_telephone_booth）。
 * <p>
 * 独立街道应急设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 * <p>
 * 碰撞箱与选择框由模型 JSON 自动计算（接入 {@link ShapeProvider} 的
 * {@code ofModel}）：形状解析由 {@code ShapeResolver} 缓存、按状态匹配模型分支
 * 并按朝向旋转后转体素。档位按 {@link ShapeDetail} 独立声明——电话亭内部为
 * 中空结构（玩家可站立空间），若按默认碰撞档位 SIMPLE 执行连通合并，
 * 全部元素会归并为一个实心外接盒而抹平镂空，故碰撞箱显式使用全频段
 * （{@code FULL}）保留中空几何，选择框同样保留全频段（FULL）精准框选，
 * 变换顺序与渲染期 {@code RotationBakedModel} 的绕 Y 轴旋转保持一致。
 * </p>
 * <p>
 * 渲染与碰撞/选择均叠加 Y 轴 +6 像素偏移：模型解析形状在旋转后向上平移，
 * 与客户端 {@code OffsetDecorator} 的顶点平移语义一致，保证选中、
 * 碰撞与视觉位置严格对齐。
 * </p>
 *
 * @see StreetBlock
 * @see ShapeProvider
 * @see ShapeDetail
 */
public class EmergencyTelephoneBoothBlock extends StreetBlock implements ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /** Y 轴抬升偏移量（单位：格），6 像素 = 0.375 格 */
    private static final float Y_OFFSET = BlockUtil.blockConstraint(6.0f);

    /** Y 轴抬升偏移量（单位：像素），供形状平移使用 */
    private static final double Y_OFFSET_PIXELS = 6.0;

    /** 渲染 / 碰撞共享的 Y 轴抬升偏移向量：同一常量实例，避免逐查询分配新数组。 */
    private static final float[] OFFSET_RAISED = new float[]{0, Y_OFFSET, 0};

    /**
     * 选择框形状缓存：以方块状态（规范实例）为键，缓存朝向旋转 + Y 轴抬升后的最终体素形状。
     * 电话亭仅含 FACING 一个状态属性（4 个状态），条目数即状态数，内存可忽略。
     */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 碰撞箱形状缓存：语义与 {@link #OUTLINE_SHAPE_CACHE} 相同，按方块状态缓存最终体素形状。
     */
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public EmergencyTelephoneBoothBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回渲染偏移：电话亭底座整体向上抬升 6 像素，
     * 与 X/Z 方向无关，故所有朝向共用同一偏移。
     *
     * @param state 当前方块状态
     * @return 三维偏移向量 float[]{X, Y, Z}
     */
    @Override
    public float[] getOffset(BlockState state) {
        // 抬升偏移与朝向无关，返回编译期常量实例即可，避免每帧分配新数组
        return OFFSET_RAISED;
    }

    /**
     * 返回碰撞箱精度档位：全频段（{@code FULL}）。
     * <p>
     * 电话亭为玩家可进入的中空设施，默认碰撞档位 SIMPLE 会把全部元素连通合并为
     * 单个实心外接盒，抹平内部门洞与站立空间，导致碰撞箱与视觉/玩法语义严重失真
     * （表现为时而能进入内部、时而不能）。此处显式选用全频段保留原始镂空几何。
     * </p>
     *
     * @return {@link ShapeLod#FULL}
     */
    @Override
    public ShapeLod getCollisionLod() {
        return ShapeLod.FULL;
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
     * 结果按状态缓存，全局仅首次查询执行旋转/平移/转体素。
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
        return OUTLINE_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getOutlineLod().apply(getShape(key)), key));
    }

    /**
     * 返回碰撞箱形状：按碰撞档位（{@link #getCollisionLod()}，FULL）旋转转体素。
     * <p>
     * 电话亭为中空结构，碰撞档位选用全频段保留镂空几何（门洞、内部站立空间），
     * 使玩家可正常进入内部，同时与选择框、渲染模型保持逐元素一致。
     * 结果按状态缓存，全局仅首次查询执行旋转/平移/转体素。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 保留镂空且朝向对齐的碰撞体素形状
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));
    }

    /**
     * 将默认姿态形状按当前朝向旋转为世界姿态，并叠加 Y 轴抬升偏移后转体素。
     * <p>
     * 旋转角度沿用 {@code Directional#getRotationAngle}（弧度）转度，
     * 与客户端 {@code RotationBakedModel} 的旋转量一致；随后按
     * {@link #getOffset} 的像素偏移整体上移，与客户端 {@code OffsetDecorator}
     * 的顶点平移语义一致，保证碰撞 / 选择与渲染位置严格对齐。
     * </p>
     *
     * @param shape 默认姿态形状
     * @param state 当前方块状态（须含 FACING 属性）
     * @return 朝向对齐并抬升后的体素形状
     */
    private VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        return shape.rotateY(Math.toDegrees(getRotationAngle(state)))
                .translate(0, Y_OFFSET_PIXELS, 0)
                .toVoxelShape();
    }
}