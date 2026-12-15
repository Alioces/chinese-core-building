package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.BlockInteraction;
import com.chinesecorebuilding.block.properties.Interactive;
import com.chinesecorebuilding.block.properties.model.Directional;
import com.chinesecorebuilding.block.properties.model.LineConnectable;
import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.block.properties.shape.ShapeDetail;
import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;
import com.chinesecorebuilding.util.shape.BlockShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 公交站柱方块（右键交互型）。
 * <p>
 * 公交站的支撑立柱。本系列<b>不再需要自动链接</b>：不继承轴向连接地基类，
 * 而是直接继承 {@link StreetBlock}（仅获得 {@code FACING} 朝向能力），
 * 左右连接位 {@code LEFT}/{@code RIGHT} 由玩家<b>空手右键</b>触发写入。
 * 与 {@link Monitor01Block} 一致，遵循 {@link Interactive} 交互范式：
 * 服务端写入方块状态，模型变体由 blockstate 加载期 multipart 切换。
 * </p>
 * <p>
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（bus_stop_pole / bus_stop_pole01 / bus_stop_pole02），
 * 覆盖映射在模型加载阶段写入纹理表。
 * </p>
 * <p>
 * 碰撞箱与选择框由模型 JSON 自动计算（接入 {@link ShapeProvider#ofModel()}）：
 * 形状解析由 {@code ShapeResolver} 按 blockstate 的 multipart 分支（left/right）
 * 匹配模型并缓存，随后按当前朝向绕 Y 轴旋转（无渲染偏移，本类非 {@code Offset}
 * 型，与渲染端 {@code RotationBakedModel} 的旋转量一致），保证碰撞/选择与
 * 视觉严格对齐。变种（bus_stop_pole01/02）缺失模型文件时由解析器回退到基础
 * 模型几何，与客户端「父继承 + 纹理覆盖」的渲染机制一致。
 * </p>
 *
 * @see StreetBlock
 * @see Interactive
 * @see StatefulTextureProvider
 * @see ShapeProvider
 * @see ShapeDetail
 */
public class BusStopPoleBlock extends StreetBlock
        implements Interactive, StatefulTextureProvider, ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /**
     * 选择框形状缓存：以方块状态（规范实例）为键，缓存朝向旋转后的最终体素形状。
     * {@code FACING × LEFT × RIGHT} 共 16 个状态，全局共享安全（BlockState 内含方块引用隔离）。
     */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 碰撞箱形状缓存：语义与 {@link #OUTLINE_SHAPE_CACHE} 相同，按方块状态缓存最终体素形状。
     */
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例），初始化朝向与左右连接状态。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public BusStopPoleBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例），初始化朝向与左右连接状态。
     * <p>
     * 父类 {@link StreetBlock} 已初始化 {@code FACING} 朝向；本类在其基础上
     * 附加左右连接位 {@code LEFT}/{@code RIGHT}（默认均未伸出）。
     * 不再调用 {@code LineConnectable#initLine}——该接口还含放置时自动探测邻居的
     * {@code onPlace} 逻辑，本系列已改为纯手动右键交互。
     * </p>
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public BusStopPoleBlock(Settings settings, Map<String, String> textureOverrides) {
        super(settings);
        this.textureOverrides = textureOverrides;
        setDefaultState(getDefaultState()
                .with(LineConnectable.LEFT, false)
                .with(LineConnectable.RIGHT, false));
    }

    /**
     * 向状态管理器注册左右连接属性。
     * <p>
     * 父类 {@link StreetBlock#appendProperties} 已通过 {@link Directional} 注册
     * {@code FACING}；这里追加注册 {@link LineConnectable#LEFT}/{@link LineConnectable#RIGHT}
     * 两个布尔连接位（属性名与 blockstate 的 multipart 分支一一对应）。
     * </p>
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(LineConnectable.LEFT, LineConnectable.RIGHT);
    }

    /**
     * 返回静态贴图覆盖处理器，复用 {@link TextureOverrideSupport} 统一工厂。
     *
     * @return 纹理变量 → 贴图路径 的静态覆盖处理器
     */
    @Override
    public TextureOverrideHandler getTextureOverrideHandler() {
        return TextureOverrideSupport.staticHandler(textureOverrides);
    }

    /**
     * 返回当前状态下的默认姿态全频形状。
     * <p>
     * 委托模型自动解析器：从 blockstate 的 multipart 分支（left/right 连接位）
     * 匹配生效模型并聚合像素盒，结果按状态共享缓存，首个查询后零解析开销。
     * 后续朝向旋转在形状方法中按需应用。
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
     * 返回公交站柱的选择箱（选中高亮轮廓），由模型 JSON 自动计算。
     * <p>
     * 全频段几何按当前朝向绕 Y 轴旋转后转体素，与渲染模型逐元素一致。
     * 结果按状态缓存：{@code FACING} 与左右连接共 16 个状态，全局共享安全。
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
     * 返回公交站柱的碰撞箱，与选择框共用同一模型几何（默认碰撞档位 SIMPLE），
     * 保证"选得到即碰得到"且底部立柱完整参与碰撞。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 朝向对齐并简化后的模型碰撞体素形状
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));
    }

    /**
     * 将默认姿态形状按当前朝向旋转为世界姿态后转体素。
     * <p>
     * 旋转角度沿用 {@code Directional#getRotationAngle}（弧度转度），与客户端
     * {@code RotationBakedModel} 的旋转量一致。本类非 {@code Offset} 型、渲染端
     * 不叠加平移，故形状不做偏移，保证碰撞/选择与视觉位置严格对齐。
     * </p>
     *
     * @param shape 默认姿态形状
     * @param state 当前方块状态（须含 FACING 属性）
     * @return 朝向对齐后的体素形状
     */
    private VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        return shape.rotateY(Math.toDegrees(getRotationAngle(state))).toVoxelShape();
    }

    /**
     * 返回空手右键交互处理器，实现支架横杆朝玩家伸出。
     * <p>
     * 行为规则：
     * <ul>
     *   <li><b>空手右键</b>：计算玩家相对方块的水平方位，判定玩家处于当前朝向的
     *       左手侧（{@code LEFT}）还是右手侧（{@code RIGHT}），写入对应连接位使
     *       支架横杆朝玩家方向伸出；若横杆已朝该侧伸出，再次右键收回（回到基础柱）。</li>
     *   <li><b>手持物品右键</b>：返回 {@link ActionResult#PASS} 放行，允许原版
     *       放置等默认行为继续执行。</li>
     * </ul>
     * 状态更新仅在服务端写入，客户端通过 blockstate 同步模型变体；
     * 渲染侧零世界依赖，与 {@link Monitor01Block} 交互范式一致。
     * </p>
     *
     * @return 空手右键伸出/收回报支架的交互处理器
     */
    @Override
    public BlockInteraction getInteraction() {
        return (state, world, pos, player, hand, hit) -> {
            // 仅空手触发伸出交互；手持物品时放行默认行为（如放置相邻方块）
            if (!player.getStackInHand(hand).isEmpty()) {
                return ActionResult.PASS;
            }
            if (!world.isClient) {
                world.setBlockState(pos, extendTowardPlayer(state, player, pos), Block.NOTIFY_ALL);
            }
            return ActionResult.SUCCESS;
        };
    }

    /**
     * 依据玩家位置计算支架横杆应伸出的目标方块状态。
     * <p>
     * 左右侧的判定沿用 {@link LineConnectable} 的玩家视角语义：
     * 面向 {@code facing} 站立时，左手侧为 {@code facing.rotateYCounterclockwise()}、
     * 右手侧为 {@code facing.rotateYClockwise()}（已在全部四个水平朝向上验证：
     * 写入 {@code LEFT=true}/{@code RIGHT=true} 后，渲染出的横杆世界方向与
     * {@code leftDirection}/{@code rightDirection} 恰好一致）。
     * 通过玩家-方块水平向量与左右侧方向的点积比较，选取夹角更小的一侧。
     * 若该侧已伸出则两个连接位均置 {@code false}（收回），实现「单击伸出 / 同侧再击收回」。
     * </p>
     *
     * @param state  当前方块状态（须含 FACING 与左右连接位）
     * @param player 交互玩家
     * @param pos    方块位置
     * @return 更新左右连接位后的方块状态
     */
    private static BlockState extendTowardPlayer(BlockState state, PlayerEntity player, BlockPos pos) {
        Direction facing = state.get(Directional.FACING);
        // 玩家相对方块中心的水平向量（忽略竖直分量）
        double dx = player.getX() - (pos.getX() + 0.5);
        double dz = player.getZ() - (pos.getZ() + 0.5);

        // 面向朝向站立时的左手侧 / 右手侧世界方向
        Direction left = facing.rotateYCounterclockwise();
        Direction right = facing.rotateYClockwise();

        // 用点积投影比较：玩家方向与左/右方向夹角更小者投影更大，取该侧伸出
        boolean extendLeft = dx * left.getOffsetX() + dz * left.getOffsetZ()
                >= dx * right.getOffsetX() + dz * right.getOffsetZ();

        boolean alreadyExtended = extendLeft
                ? state.get(LineConnectable.LEFT)
                : state.get(LineConnectable.RIGHT);
        if (alreadyExtended) {
            // 同侧再击：收回支架，回到独立基础柱
            return state.with(LineConnectable.LEFT, false).with(LineConnectable.RIGHT, false);
        }
        return extendLeft
                ? state.with(LineConnectable.LEFT, true).with(LineConnectable.RIGHT, false)
                : state.with(LineConnectable.LEFT, false).with(LineConnectable.RIGHT, true);
    }
}