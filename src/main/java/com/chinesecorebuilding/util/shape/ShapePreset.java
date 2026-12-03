package com.chinesecorebuilding.util.shape;

import net.minecraft.util.shape.VoxelShape;

import java.util.List;

/**
 * 方块形状预设枚举，内置常用碰撞体积模板。
 * <p>
 * 每个预设都缓存了一份不可变 {@link BlockShape}，可用于构建
 * <b>碰撞箱</b> {@code getCollisionShape} 或 <b>选择箱</b> {@code getOutlineShape}，
 * 两种箱子复用同一份体积数据，避免手写坐标漂移或不一致。
 * </p>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * // 获取竖活板门绕 Y 轴旋转 90° 后的碰撞箱 / 选择箱
 * BlockShape shape = ShapePreset.TRAPDOOR_VERTICAL.toShape().rotateY(90);
 * VoxelShape collision = shape.toVoxelShape();
 * VoxelShape outline = shape.toVoxelShape();
 * </pre>
 */
public enum ShapePreset {

    /** 空气：无体积，完全空心。 */
    AIR(List.of()),

    /** 整块：占满整格 16×16×16 像素。 */
    FULL_BLOCK(List.of(PixelBox.of(0, 0, 0, 16, 16, 16))),

    /** 下半台阶：底部 8 像素高，顶部 8 像素空心。 */
    SLAB_BOTTOM(List.of(PixelBox.of(0, 0, 0, 16, 8, 16))),

    /** 上半台阶：顶部 8 像素高，底部 8 像素空心。 */
    SLAB_TOP(List.of(PixelBox.of(0, 8, 0, 16, 16, 16))),

    /**
     * 竖直活板门（居中版）：竖立在格内中央的薄板。
     * <p>
     * 默认板面朝南北方向（Z 轴方向厚 3 像素、居中），y 占满整格、x 占满整格；
     * 适合浮空或悬挑结构中的独立隔板。需要其他朝向时通过
     * {@link BlockShape#rotateY(double)} 旋转即可。
     * </p>
     */
    TRAPDOOR_VERTICAL(List.of(PixelBox.of(0, 0, 6.5, 16, 16, 9.5))),

    /**
     * 竖直活板门（贴面版）：紧贴方块表面的薄板。
     * <p>
     * 默认板面紧贴南面（+Z 方向，Z 轴厚 3 像素、位于 13~16），y 占满整格、x 占满整格；
     * 适合贴墙的门牌、护板等表面结构。需要其他朝向时通过
     * {@link BlockShape#rotateY(double)} 旋转即可，旋转后板面贴合对应的朝向墙壁。
     * </p>
     */
    TRAPDOOR_VERTICAL_WALL(List.of(PixelBox.of(0, 0, 13, 16, 16, 16))),

    /**
     * 平铺活板门：水平平铺在地面的薄板（关闭状态的活板门）。
     * <p>
     * y 轴仅厚 3 像素、贴地，x/z 占满整格，适合井盖、地漏等地面覆盖物；
     * 厚度与原版活板门一致（0.1875 格）。
     * </p>
     */
    TRAPDOOR_HORIZONTAL(List.of(PixelBox.of(0, 0, 0, 16, 3, 16))),

    /**
     * 头颅：站立放置的头颅类装饰物（数值对齐原版骷髅）。
     * <p>
     * 由 8×8×8 的头颅主体与 4×4×4 的颈部底座组成，主体 x/z 居中
     * （4~12 像素），底座位于底面正中心（6~10 像素），可站立于地面。
     * </p>
     */
    HEAD(List.of(
            PixelBox.of(4, 0, 4, 12, 8, 12),
            PixelBox.of(6, 0, 6, 10, 4, 10))),

    /**
     * 墙：独立矮墙段（数值对齐原版墙的无连接形态）。
     * <p>
     * 由 13 像素高的整格底座（0~13）与顶部的 8 像素宽立柱（4~12，贯穿底座高到底部 16）
     * 组成，形成矮墙柱轮廓；本预设为静态体积，不含动态连接逻辑，
     * 多段墙的连接需由方块按邻居组合派生（暂由预设库外处理）。
     * </p>
     */
    WALL(List.of(
            PixelBox.of(0, 0, 0, 16, 13, 16),
            PixelBox.of(4, 0, 4, 12, 16, 12))),

    /**
     * 栅栏：独立的栅栏立柱（数值对齐原版栅栏的柱状部分）。
     * <p>
     * 4×16×4 的竖直立柱，位于格内正中心（6~10 像素）；原版栅栏的横向连接杆
     * 需按邻居状态组合，此处仅提供静态立柱体积，需要带横杆的形态
     * 可通过链式旋转或派生预设实现。
     * </p>
     */
    FENCE(List.of(PixelBox.of(6, 0, 6, 10, 16, 10))),

    /**
     * 立柱：通用的实心方柱（可用作路灯、廊柱、围墙立柱等）。
     * <p>
     * 6×16×6 的竖直方柱，位于格内正中心（5~11 像素），是各类柱型结构
     * 的基础方柱预设。
     * </p>
     */
    POST(List.of(PixelBox.of(5, 0, 5, 11, 16, 11)));

    private final BlockShape shape;

    ShapePreset(List<PixelBox> boxes) {
        this.shape = BlockShape.of(boxes);
    }

    /**
     * 取该预设对应的不可变形状，可继续链式旋转。
     *
     * @return 预设形状实例
     */
    public BlockShape toShape() {
        return shape;
    }

    /**
     * 便捷方法：直接获取该预设（或其旋转派生结果）对应的体素形状。
     *
     * @return 预设默认姿态下合成后的 VoxelShape
     */
    public VoxelShape toVoxelShape() {
        return shape.toVoxelShape();
    }
}