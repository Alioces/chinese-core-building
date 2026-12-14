package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.shape.ShapeDetail;
import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.shape.BlockShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 模型自动算形街道方块基类。
 * <p>
 * 为街道设施方块统一提供基于模型 JSON 自动计算的碰撞箱 / 选择箱接线：
 * 继承本类后无需再手写任何形状方法，几何由 {@link ShapeProvider#ofModel()}
 * 从 blockstate / 模型 JSON 自动解析（与渲染模型天然一致），再按当前朝向
 * 绕 Y 轴旋转、叠加渲染偏移（{@link StreetBlock#getOffset}，格换算像素）后
 * 转体素，最终形状按状态缓存消除热路径重复构建。
 * </p>
 * <p>
 * 变换顺序与渲染管线一致——先 {@code RotationDecorator} 旋转、
 * 后 {@code OffsetDecorator} 平移，保证碰撞 / 选择与视觉位置严格对齐。
 * 渲染偏移默认零，子类按需覆写 {@link #getOffset}（如路灯杆、顶棚支架的朝向偏移）。
 * </p>
 * <p>
 * 精度档位遵循 {@link ShapeDetail} 默认值：选择框 FULL（逐元素精确）、
 * 碰撞箱 SIMPLE（连通合并减少碰撞体数量）；需要镂空中空的方块子类可覆写
 * {@link #getCollisionLod()} 保留全频段。
 * </p>
 *
 * @see ShapeProvider
 * @see ShapeDetail
 * @see StreetBlock
 */
public abstract class ModelShapeStreetBlock extends StreetBlock implements ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /** 渲染偏移（格）换算为形状平移（像素）的系数：1 格 = 16 像素。 */
    private static final double PIXELS_PER_BLOCK = 16.0;

    /**
     * 选择框形状全局缓存：以方块状态（规范实例）为键，缓存朝向旋转 + 偏移后的
     * 最终体素形状。BlockState 内含方块引用，不同方块不同状态天然隔离，全局共享安全。
     */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 碰撞箱形状全局缓存：语义与 {@link #OUTLINE_SHAPE_CACHE} 相同，按方块状态缓存最终体素形状。
     */
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    protected ModelShapeStreetBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回当前状态下的默认姿态全频形状。
     * <p>
     * 委托模型自动解析器，结果按状态共享缓存，首个查询后零解析开销。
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
     * 返回选择框形状：全频段几何按当前朝向旋转、叠加渲染平移后转体素。
     * <p>
     * 选择框保留完整模型几何，使框选线框与渲染逐元素一致；结果按状态缓存。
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
     * 返回碰撞箱形状：按碰撞档位（默认 {@link ShapeDetail#getCollisionLod()} SIMPLE）
     * 旋转转体素，结果按状态缓存。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 面向对齐并简化后的碰撞体素形状
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));
    }

    /**
     * 将默认姿态形状按当前朝向旋转为世界姿态，并叠加渲染偏移后转体素。
     * <p>
     * 旋转角度沿用 {@code Directional#getRotationAngle}（弧度转度），
     * 与客户端 {@code RotationBakedModel} 的旋转量一致；随后按 {@link #getOffset}
     * 的偏移（格）乘以 {@link #PIXELS_PER_BLOCK} 换算为像素平移，
     * 与客户端 {@code OffsetDecorator} 的顶点平移语义一致，保证碰撞 / 选择与渲染位置严格对齐。
     * </p>
     *
     * @param shape 默认姿态形状
     * @param state 当前方块状态（须含 FACING 属性）
     * @return 朝向对齐并偏移后的体素形状
     */
    protected VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        float[] offset = getOffset(state);
        return shape.rotateY(Math.toDegrees(getRotationAngle(state)))
                .translate(offset[0] * PIXELS_PER_BLOCK, offset[1] * PIXELS_PER_BLOCK, offset[2] * PIXELS_PER_BLOCK)
                .toVoxelShape();
    }
}