package com.chinesecorebuilding.block.properties.model;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/**
 * 轴向（左右）连接能力接口。
 * <p>
 * 为长椅、公交站柱等「沿自身朝向左右两侧延伸」的方块提供动态连接能力。
 * 与 {@link Connectable}（四方向栅栏式连接）不同，本接口只关心方块左右两侧，
 * 依据 {@link Directional} 的 {@code FACING} 朝向把「左/右」映射到世界坐标的
 * 两个水平方向，并在放置时、邻居变化时自动刷新左右连接位。
 * </p>
 * <p>
 * <b>设计要点：</b>
 * <ul>
 *     <li>继承 {@link Directional} 以获得 {@code FACING} 朝向与渲染旋转；左右方向由
 *         {@link #leftDirection}/{@link #rightDirection} 从朝向推导，<b>不</b>使用
 *         blockstate 的 {@code y} 旋转字段（旋转仍由客户端 {@code RotationBakedModel} 完成）。</li>
 *     <li>仅需两个布尔属性 {@link #LEFT} / {@link #RIGHT}；「两侧都连接」的中间段
 *         （{@code @long} 模型）由 blockstate 读取 {@code left=true, right=true} 复合条件派生，
 *         避免引入非法三布尔状态。</li>
 *     <li>{@code getStateForNeighborUpdate} 是 {@link Block} 的类方法，Java 类方法优先于
 *         接口 default 方法，无法在接口中覆盖。因此参照 {@link Connectable} 提供独立命名的
 *         {@link #updateConnection} 挂钩，由地基类 {@code AbstractLineConnectingBlock}
 *         在重写 {@code getStateForNeighborUpdate} 时分派。</li>
 * </ul>
 * </p>
 * <p>
 * 使用方式：
 * <pre>
 * // 推荐：直接继承配套地基类 AbstractLineConnectingBlock，零样板
 * public class BenchBlock extends AbstractLineConnectingBlock implements Layered {
 *     public BenchBlock(Settings settings) { super(settings); }
 * }
 * </pre>
 * </p>
 *
 * @see Directional
 * @see Connectable
 * @see com.chinesecorebuilding.block.AbstractLineConnectingBlock
 */
public interface LineConnectable extends Directional {

    /** 左侧连接属性，值为 {@code true} 表示与左侧邻居相连。 */
    BooleanProperty LEFT = BooleanProperty.of("left");

    /** 右侧连接属性，值为 {@code true} 表示与右侧邻居相连。 */
    BooleanProperty RIGHT = BooleanProperty.of("right");

    /**
     * 计算当前方块「左」侧对应的世界方向。
     * <p>
     * 采用玩家视角约定：面向 {@code facing} 站立时，左手方向为
     * {@code facing.rotateYCounterclockwise()}（逆时针旋转 90°）。
     * 例如面向北（NORTH）时左手侧为西（WEST）。
     * </p>
     *
     * @param facing 方块当前朝向
     * @return 左侧对应的水平方向
     */
    default Direction leftDirection(Direction facing) {
        return facing.rotateYCounterclockwise();
    }

    /**
     * 计算当前方块「右」侧对应的世界方向。
     * <p>
     * 采用玩家视角约定：面向 {@code facing} 站立时，右手方向为
     * {@code facing.rotateYClockwise()}（顺时针旋转 90°）。
     * 例如面向北（NORTH）时右手侧为东（EAST）。
     * </p>
     *
     * @param facing 方块当前朝向
     * @return 右侧对应的水平方向
     */
    default Direction rightDirection(Direction facing) {
        return facing.rotateYClockwise();
    }

    /**
     * 初始化朝向与左右连接相关状态。
     * <p>
     * 先委托 {@link Directional#initDirection} 设置默认朝向（NORTH），
     * 再附加 {@link #LEFT}/{@link #RIGHT} 两个连接属性（均为 {@code false}）。
     * 实现类应在构造函数中配合 {@code setDefaultState} 使用：
     * <pre>
     * setDefaultState(initLine(getDefaultState()));
     * </pre>
     * 必须在 {@link Block} 构造函数执行完毕后调用（即子类构造函数体内）。
     * </p>
     *
     * @param currentState 当前默认方块状态（来自 {@code getDefaultState()}）
     * @return 附加朝向与左右连接属性后的新默认状态
     */
    default BlockState initLine(BlockState currentState) {
        return Directional.super.initDirection(currentState)
                .with(LEFT, false)
                .with(RIGHT, false);
    }

    /**
     * 向状态管理器注册朝向与左右连接属性。
     * <p>
     * 覆盖父接口 {@link Directional#appendProperties}：先委托其注册 {@code FACING}，
     * 再追加注册 {@link #LEFT}/{@link #RIGHT}。实现类必须在
     * {@link Block#appendProperties} 中显式委托此方法：
     * <pre>
     * LineConnectable.super.appendProperties(builder);
     * </pre>
     * </p>
     *
     * @param builder 状态管理器构建器
     */
    @Override
    default void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        Directional.super.appendProperties(builder);
        builder.add(LEFT, RIGHT);
    }

    /**
     * 判定是否应与指定方向的邻居相连。
     * <p>
     * 默认实现：只要邻居方块也实现了 {@link LineConnectable} 即相连。
     * 配套地基类 {@code AbstractLineConnectingBlock} 会重写为「仅同类方块相连」，
     * 更贴近直觉。实现类可按需重写以扩展连接规则（如跨方块类型连接）。
     * </p>
     *
     * @param neighborState 邻居方块的当前状态
     * @param direction     从当前方块指向邻居的方向（约定为左/右侧方向之一）
     * @return {@code true} 表示该侧应建立连接
     */
    default boolean canConnect(BlockState neighborState, Direction direction) {
        return neighborState.getBlock() instanceof LineConnectable;
    }

    /**
     * 放置时自动探测左右邻居并初始化连接状态。
     * <p>
     * 覆盖 {@link Directional#onPlace}：先委托其根据玩家朝向设置 {@code FACING}，
     * 再依据朝向推导出左右方向，探测两个方向的邻居并写入 {@link #LEFT}/{@link #RIGHT}。
     * 由 {@link com.chinesecorebuilding.block.CustomBlock#getPlacementState} 自动分派。
     * </p>
     *
     * @param baseState 父类的初始放置状态
     * @param ctx       物品放置上下文，包含放置位置与世界信息
     * @return 附加朝向与左右连接属性后的方块状态
     */
    @Override
    default BlockState onPlace(BlockState baseState, ItemPlacementContext ctx) {
        BlockState directional = Directional.super.onPlace(baseState, ctx);
        Direction facing = directional.get(FACING);
        World world = ctx.getWorld();
        BlockPos pos = ctx.getBlockPos();

        Direction left = leftDirection(facing);
        Direction right = rightDirection(facing);
        return directional
                .with(LEFT, canConnect(world.getBlockState(pos.offset(left)), left))
                .with(RIGHT, canConnect(world.getBlockState(pos.offset(right)), right));
    }

    /**
     * 刷新左右方向的连接状态（邻居更新挂钩）。
     * <p>
     * 因 {@code Block#getStateForNeighborUpdate} 是类方法、接口 default 方法无法覆盖，
     * 本方法作为独立命名的挂钩，由地基类 {@code AbstractLineConnectingBlock} 在重写
     * {@code getStateForNeighborUpdate} 时分派。仅当邻居变化方向恰好是当前方块的
     * 左/右侧时才刷新对应连接位，其余方向原样返回。
     * </p>
     *
     * @param state        当前方块状态
     * @param direction    邻居变化发生的方向
     * @param neighborState 变化后的邻居状态
     * @return 刷新对应连接位后的方块状态（非左右方向时原样返回）
     */
    default BlockState updateConnection(BlockState state, Direction direction, BlockState neighborState) {
        Direction facing = state.get(FACING);
        if (direction == leftDirection(facing)) {
            return state.with(LEFT, canConnect(neighborState, direction));
        }
        if (direction == rightDirection(facing)) {
            return state.with(RIGHT, canConnect(neighborState, direction));
        }
        return state;
    }
}