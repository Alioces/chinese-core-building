package com.chinesecorebuilding.block.properties.model;

import com.chinesecorebuilding.block.CustomBlock;
import com.chinesecorebuilding.util.PlacementBehavior;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.Map;

/**
 * 连接型方块能力接口。
 * <p>
 * 为方块提供「栅栏式」动态连接能力：记录四个水平方向（北/东/南/西）的连接状态，
 * 并在放置时、邻居方块变化时自动刷新连接。与 {@link Directional} / {@link Rotatable}
 * 这类「放置时一次性确定、之后不变」的静态朝向能力不同，连接状态是<b>动态</b>的——
 * 旁边放置/拆除方块后，对应方向的连接位会立即更新。
 * </p>
 * <p>
 * <b>设计要点：</b>
 * <ul>
 *     <li>连接状态由数据层的 blockstate multipart 读取，不经过客户端
 *         {@code RotationBakedModel} 变换，因此本接口<b>不</b>继承 {@link ModelWorldTransformer}，
 *         避免与 multipart 中的 {@code y} 旋转产生双重旋转。</li>
 *     <li>{@code getStateForNeighborUpdate} 是 {@link Block} 的类方法，Java 类方法优先于
 *         接口 default 方法，无法直接在接口中覆盖。因此参照 {@link PlacementBehavior} 的模式，
 *         提供独立命名的 {@link #updateConnection} 挂钩，由地基类
 *         {@code ConnectingBlock} 在重写 {@code getStateForNeighborUpdate} 时分派。</li>
 * </ul>
 * </p>
 * <p>
 * 使用方式：
 * <pre>
 * // 推荐：直接继承配套地基类 ConnectingBlock，零样板
 * public class GuardrailBlock extends ConnectingBlock {
 *     public GuardrailBlock(Settings settings) { super(settings); }
 * }
 * </pre>
 * </p>
 *
 * @see com.chinesecorebuilding.block.ConnectingBlock
 * @see PlacementBehavior
 * @see Properties#NORTH
 */
public interface Connectable extends PlacementBehavior {

    /** 北向连接属性，值为 {@code true} 表示与北方邻居相连。 */
    BooleanProperty NORTH = Properties.NORTH;

    /** 东向连接属性，值为 {@code true} 表示与东方邻居相连。 */
    BooleanProperty EAST = Properties.EAST;

    /** 南向连接属性，值为 {@code true} 表示与南方邻居相连。 */
    BooleanProperty SOUTH = Properties.SOUTH;

    /** 西向连接属性，值为 {@code true} 表示与西方邻居相连。 */
    BooleanProperty WEST = Properties.WEST;

    /**
     * 方向到连接属性的映射。
     * <p>
     * 放置与邻居更新时，通过此映射将 {@link Direction} 定位到对应的 {@link BooleanProperty}，
     * 避免在每个方法中写四段重复的方向判断。
     * </p>
     */
    Map<Direction, BooleanProperty> FACING_PROPERTIES = Map.of(
            Direction.NORTH, NORTH,
            Direction.EAST, EAST,
            Direction.SOUTH, SOUTH,
            Direction.WEST, WEST
    );

    /**
     * 初始化连接相关状态。
     * <p>
     * 接收当前默认状态，返回四个连接属性全部置为 {@code false} 后的新默认状态。
     * 实现类应在构造函数中配合 {@code setDefaultState} 使用：
     * <pre>
     * setDefaultState(initConnect(getDefaultState()));
     * </pre>
     * 必须在 {@link Block} 构造函数执行完毕后调用（即子类构造函数体内）。
     * </p>
     *
     * @param currentState 当前默认方块状态（来自 {@code getDefaultState()}）
     * @return 附加四个连接属性（均为 {@code false}）后的新默认状态
     */
    default BlockState initConnect(BlockState currentState) {
        return currentState
                .with(NORTH, false)
                .with(EAST, false)
                .with(SOUTH, false)
                .with(WEST, false);
    }

    /**
     * 向状态管理器注册四个连接属性。
     * <p>
     * 由于 Java 类方法优先于接口默认方法，实现类必须在
     * {@link Block#appendProperties} 中显式委托此方法：
     * <pre>
     * Connectable.super.appendProperties(builder);
     * </pre>
     * </p>
     *
     * @param builder 状态管理器构建器
     */
    default void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    /**
     * 判定是否应与指定方向的邻居相连。
     * <p>
     * 默认实现：只要邻居方块也实现了 {@link Connectable} 即相连。
     * 配套地基类 {@code ConnectingBlock} 会重写为「仅同类方块相连」，
     * 更贴近原版栅栏的直觉。实现类可按需重写以扩展连接规则
     * （如额外连接实心方块、连接栅栏门等）。
     * </p>
     *
     * @param neighborState        邻居方块的当前状态
     * @param neighborIsFullSquare 邻居面向我方的一面是否为实心面（{@code true} 表示实心）
     * @param direction            从当前方块指向邻居的方向
     * @return {@code true} 表示该方向应建立连接
     */
    default boolean canConnect(BlockState neighborState, boolean neighborIsFullSquare, Direction direction) {
        return neighborState.getBlock() instanceof Connectable;
    }

    /**
     * 放置时自动探测四个水平方向邻居并初始化连接状态。
     * <p>
     * {@link PlacementBehavior#onPlace} 的实现，由
     * {@link CustomBlock#getPlacementState} 自动分派。
     * 子类无需覆盖任何方法即可获得放置时的自动连接探测。
     * </p>
     *
     * @param baseState 父类的初始放置状态
     * @param ctx       物品放置上下文，包含放置位置与世界信息
     * @return 附加四个连接属性后的方块状态
     */
    @Override
    default BlockState onPlace(BlockState baseState, ItemPlacementContext ctx) {
        World world = ctx.getWorld();
        BlockPos pos = ctx.getBlockPos();
        BlockState result = baseState;
        for (Direction direction : FACING_PROPERTIES.keySet()) {
            BlockPos neighborPos = pos.offset(direction);
            BlockState neighborState = world.getBlockState(neighborPos);
            boolean fullSquare = neighborState.isSideSolidFullSquare(world, neighborPos, direction.getOpposite());
            result = result.with(FACING_PROPERTIES.get(direction), canConnect(neighborState, fullSquare, direction));
        }
        return result;
    }

    /**
     * 刷新指定方向的连接状态（邻居更新挂钩）。
     * <p>
     * 因 {@code Block#getStateForNeighborUpdate} 是类方法、接口 default 方法无法覆盖，
     * 本方法作为独立命名的挂钩，由地基类 {@code ConnectingBlock} 在重写
     * {@code getStateForNeighborUpdate} 时分派。仅水平方向会刷新连接位，
     * 其余方向原样返回。
     * </p>
     *
     * @param state        当前方块状态
     * @param direction    邻居变化发生的方向
     * @param neighborState 变化后的邻居状态
     * @param neighborPos  邻居方块位置
     * @param world        世界访问接口
     * @return 刷新对应方向连接位后的方块状态（非水平方向时原样返回）
     */
    default BlockState updateConnection(BlockState state, Direction direction,
                                        BlockState neighborState, BlockPos neighborPos, WorldAccess world) {
        if (!direction.getAxis().isHorizontal()) {
            return state;
        }
        boolean fullSquare = neighborState.isSideSolidFullSquare(world, neighborPos, direction.getOpposite());
        return state.with(FACING_PROPERTIES.get(direction), canConnect(neighborState, fullSquare, direction));
    }
}