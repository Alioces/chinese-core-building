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
     * 竖直活板门：竖立在格内的薄板。
     * <p>
     * 默认板面朝南北方向（Z 轴方向厚 3 像素、居中），y 占满整格、x 占满整格；
     * 需要其他朝向时通过 {@link BlockShape#rotateY(double)} 旋转即可。
     * </p>
     */
    TRAPDOOR_VERTICAL(List.of(PixelBox.of(0, 0, 6.5, 16, 16, 9.5)));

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