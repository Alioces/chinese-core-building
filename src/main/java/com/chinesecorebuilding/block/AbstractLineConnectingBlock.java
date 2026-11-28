package com.chinesecorebuilding.block;

import com.chinesecorebuilding.block.properties.model.LineConnectable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

/**
 * 轴向连接型方块实现地基类。
 * <p>
 * 继承标示类 {@link LineConnectingBlock} 并直接实现能力接口 {@link LineConnectable}，
 * 统一封装轴向连接方块共有的样板代码：
 * <ul>
 *     <li>构造函数中通过 {@link LineConnectable#initLine} 初始化朝向与左右连接属性</li>
 *     <li>{@link #appendProperties} 委托注册 {@code FACING}、{@code LEFT}、{@code RIGHT}</li>
 *     <li>{@link #canConnect} 收紧为「仅同类方块相连」，贴近直觉</li>
 *     <li>{@link #getStateForNeighborUpdate} 重写并委托 {@link LineConnectable#updateConnection}，
 *         实现邻居变化时左右连接状态的动态刷新</li>
 * </ul>
 * </p>
 * <p>
 * 具体轴向连接方块（如长椅、公交站柱）只需继承本类并处理自身渲染层/纹理状态：
 * <pre>
 * public class BenchBlock extends AbstractLineConnectingBlock implements Layered {
 *     public BenchBlock(Settings settings) { super(settings); }
 *
 *     &#64;Override
 *     public RenderLayerType getRenderLayerType() { return RenderLayerType.CUTOUT; }
 * }
 * </pre>
 * </p>
 * <p>
 * <b>能力绑定位置说明：</b>{@link LineConnectable} 经由 {@code Directional} 的
 * {@code appendProperties} 为 public default 方法，与
 * {@link net.minecraft.block.Block#appendProperties} 的 protected 版本存在可见性冲突，
 * 故标示类 {@link LineConnectingBlock} 不绑定该接口，而由本实现地基类直接
 * {@code implements LineConnectable}，使 {@code LineConnectable.super} 委托语法合法。
 * </p>
 *
 * @see LineConnectingBlock
 * @see LineConnectable
 * @see AbstractConnectingBlock
 */
public abstract class AbstractLineConnectingBlock extends LineConnectingBlock implements LineConnectable {

    /**
     * 构造函数，初始化默认朝向（NORTH）与左右连接状态（均未连接）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    protected AbstractLineConnectingBlock(Settings settings) {
        super(settings);
        setDefaultState(initLine(getDefaultState()));
    }

    /**
     * 向状态管理器注册朝向与左右连接属性。
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        LineConnectable.super.appendProperties(builder);
    }

    /**
     * 判定是否与邻居相连。
     * <p>
     * 实现地基类收紧为「仅同类方块相连」，实现类可按需重写以扩展连接规则。
     * </p>
     *
     * @param neighborState 邻居方块的当前状态
     * @param direction     从当前方块指向邻居的方向
     * @return 邻居与当前方块为同一类时返回 {@code true}
     */
    @Override
    public boolean canConnect(BlockState neighborState, Direction direction) {
        return neighborState.getBlock() == this;
    }

    /**
     * 邻居变化时动态刷新左右连接状态。
     * <p>
     * 仅当邻居变化方向恰为当前方块的左/右侧时，委托给
     * {@link LineConnectable#updateConnection} 刷新对应连接位；
     * 其余方向走父类默认逻辑（本模组轴向连接方块无垂直连接，直接透传）。
     * </p>
     *
     * @param state        当前方块状态
     * @param direction    邻居变化发生的方向
     * @param neighborState 变化后的邻居状态
     * @param world        世界访问接口
     * @param pos          当前方块位置
     * @param neighborPos  邻居方块位置
     * @return 刷新连接位后的方块状态
     */
    // yarn 1.20.1 映射中该方法被标记 @Deprecated，但它仍是响应邻居变化的唯一标准入口
    // （原版 FenceBlock/WallBlock 亦覆盖此法），无真实替代，故显式抑制弃用警告
    @SuppressWarnings("deprecation")
    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction,
                                                BlockState neighborState, WorldAccess world,
                                                BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.get(FACING);
        if (direction == leftDirection(facing) || direction == rightDirection(facing)) {
            return updateConnection(state, direction, neighborState);
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }
}