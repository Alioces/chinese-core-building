package com.chinesecorebuilding.block.properties.shape;

import com.chinesecorebuilding.util.shape.BlockShape;
import com.chinesecorebuilding.util.shape.ShapePreset;
import com.chinesecorebuilding.util.shape.ShapeResolver;
import net.minecraft.block.BlockState;

/**
 * 语义形状提供接口。
 * <p>
 * 声明式描述方块形状几何的<b>能力储备</b>接口：提供一个方块当前状态下的
 * <b>默认姿态</b>几何（未应用旋转 / 平移的全频段盒集）。本接口属于按需注册的
 * 接口隔离设计——不依赖任何基类分派或全局注册表，是否接入完全由方块自主决定
 * （<b>谁需要谁实现，谁实现谁接线</b>）。实现方块自行覆写
 * {@code getOutlineShape} / {@code getCollisionShape} 并调用本接口返回的几何，
 * 再按需叠加自身需要的旋转 / 偏移与 LOD 派生（见 {@link ShapeDetail}）。
 * </p>
 * <p>
 * 与语义白名单 {@link ShapePreset} 仅作为几何素材库不同，本接口将"取几何"这一步
 * 收敛为单一契约；但它<b>不</b>替代方块自行实现 {@code getOutlineShape} /
 * {@code getCollisionShape} 的职责——那是接入方自己的接线工作。
 * </p>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * // 按需接入预设形状：实现本接口，并在方块自身的形状方法中接线
 * public class CurbBlock extends StreetBlock implements ShapeProvider {
 *     private static final ShapeProvider SHAPE = ShapeProvider.ofPreset(ShapePreset.SLAB_TOP);
 *
 *     &#64;Override
 *     public BlockShape getShape(BlockState state) {
 *         return SHAPE.getShape(state);
 *     }
 *
 *     &#64;Override
 *     public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
 *         // 选择框全频段，可直接转体素
 *         return getShape(state).toVoxelShape();
 *     }
 * }
 * </pre>
 *
 * @see BlockShape
 * @see ShapePreset
 * @see ShapeDetail
 */
public interface ShapeProvider {

    /**
     * 返回方块在当前状态下的默认姿态形状。
     * <p>
     * 返回的应为<b>全频段</b>几何（不做精度简化），且<b>不含</b>旋转与平移等
     * 世界变换——旋转（{@code BlockShape.rotateX/Y}）、偏移、LOD 派生等后续
     * 处理由接入方在方块自身的形状方法中按需自行应用。
     * 方块可按状态返回不同形状（如高度 6 时返回阶梯状盒集）。
     * </p>
     *
     * @param state 当前方块状态
     * @return 默认姿态下的形状几何（不可变实例）
     */
    BlockShape getShape(BlockState state);

    /**
     * 静态工厂：以预设声明形状。
     * <p>
     * 将固定预设包装为按状态返回该预设形状的 {@code ShapeProvider}。
     * 预设形状在创建时构造一次，后续状态查询零开销。
     * </p>
     *
     * @param preset 语义形状预设
     * @return 始终返回该预设形状的提供者
     */
    static ShapeProvider ofPreset(ShapePreset preset) {
        BlockShape shape = preset.toShape();
        return state -> shape;
    }

    /**
     * 静态工厂：以模型自动解析声明形状。
     * <p>
     * 自动读取方块 blockstate / 模型 JSON，聚合成与渲染一致的几何形状。
     * 适用于模型精邃、无法用预设概括的方块；几何由
     * {@link ShapeResolver} 按状态缓存解析，首个查询开销过后零共享成本。
     * </p>
     *
     * @return 始终自动解析该方块当前状态形状的提供者
     */
    static ShapeProvider ofModel() {
        return ShapeResolver.INSTANCE::resolve;
    }
}