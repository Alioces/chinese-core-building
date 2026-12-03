package com.chinesecorebuilding.block.properties.shape;

import com.chinesecorebuilding.util.shape.ShapeLod;

/**
 * 形状精度档位配置接口。
 * <p>
 * 允许一个方块独立声明<b>碰撞箱</b>与<b>选择框</b>各自的 LOD 档位，
 * 两者不强绑定：碰撞箱默认使用低频简化（{@link ShapeLod#SIMPLE}）降低物理计算压力，
 * 选择框默认保留全频段线框（{@link ShapeLod#FULL}）保证框选精准。
 * </p>
 * <p>
 * 本接口是<b>能力储备</b>：只提供按需覆写的两个档位取值，不参与任何自动分派。
 * 方块在自身 {@code getCollisionShape} / {@code getOutlineShape} 接线时按需
 * 读取默认档位或覆盖档位，再对 {@link ShapeProvider} 提供的全频段几何做
 * LOD 派生。
 * </p>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * // 自定义精度：碰撞箱使用最粗粒度整体外接盒，选择框保留全频段线框
 * public class BusStopRoofBlock extends StreetBlock implements ShapeDetail {
 *     &#64;Override
 *     public ShapeLod getCollisionLod() { return ShapeLod.BASE; }
 * }
 * </pre>
 *
 * @see ShapeLod
 * @see ShapeProvider
 */
public interface ShapeDetail {

    /**
     * 返回碰撞箱的精读档位。
     * <p>
     * 低频档位会合并细节盒、减少碰撞体数量，换取更低的物理查询开销。
     * </p>
     *
     * @return 碰撞箱 LOD 档位，默认 {@link ShapeLod#SIMPLE}
     */
    default ShapeLod getCollisionLod() {
        return ShapeLod.SIMPLE;
    }

    /**
     * 返回选择框的精读档位。
     * <p>
     * 高频档位保留完整几何，使框选线框与渲染模型逐元素一致。
     * </p>
     *
     * @return 选择框 LOD 档位，默认 {@link ShapeLod#FULL}
     */
    default ShapeLod getOutlineLod() {
        return ShapeLod.FULL;
    }
}