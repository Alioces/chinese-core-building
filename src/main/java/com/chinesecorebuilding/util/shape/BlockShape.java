package com.chinesecorebuilding.util.shape;

import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.ArrayList;
import java.util.List;

/**
 * 不可变的方块形状容器，统一管理碰撞箱与选择箱的形状数据。
 * <p>
 * 由一组像素坐标系 {@link PixelBox} 聚合而成，支持链式旋转
 * （如 {@code shape.rotateX(90).rotateY(45).rotateZ(180)}），
 * 旋转围绕方块中心 {@value #CENTER} 像素进行，每次旋转返回新实例（不修改原形状）。
 * </p>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * // 竖直活板门先绕 Y 轴旋转 90°，再绕 X 轴旋转 30°，得到碰撞箱与选择箱
 * BlockShape shape = ShapePreset.TRAPDOOR_VERTICAL.toShape()
 *         .rotateY(90)
 *         .rotateX(30);
 * VoxelShape collision = shape.toVoxelShape();
 * VoxelShape outline = shape.toVoxelShape();
 * </pre>
 */
public final class BlockShape {

    /** 方块中心在像素坐标系中的坐标，所有旋转默认绕此中心进行。 */
    public static final double CENTER = 8.0;

    private final List<PixelBox> boxes;

    /** 构造时一次性构建好 VoxelShape，后续查询零开销（碰撞查询为高频调用）。 */
    private final VoxelShape voxelShape;

    private BlockShape(List<PixelBox> boxes) {
        this.boxes = List.copyOf(boxes);
        this.voxelShape = buildVoxelShape(this.boxes);
    }

    /**
     * 由像素盒列表创建形状。
     *
     * @param boxes 像素坐标系下的轴对齐盒列表（不做拷贝，构造器内部会防御性复制）
     * @return 新的不可变形状
     */
    public static BlockShape of(List<PixelBox> boxes) {
        return new BlockShape(boxes);
    }

    /**
     * 创建空形状（无体积，可用于空气格占位）。
     *
     * @return 空形状
     */
    public static BlockShape empty() {
        return new BlockShape(List.of());
    }

    /**
     * 绕 X 轴（东西方向）旋转指定角度。
     * <p>
     * 采用右手系，角度以度为单位；非 90° 整数倍旋转会退化为取旋转后角点的外接轴对齐盒，
     * 以保证 VoxelShape 仍为轴对齐（Minecraft 体素要求）。
     * </p>
     *
     * @param degrees 旋转角度（度）
     * @return 旋转后的新形状实例
     */
    public BlockShape rotateX(double degrees) {
        return rotate(Axis.X, degrees);
    }

    /**
     * 绕 Y 轴（竖直方向）旋转指定角度。
     *
     * @param degrees 旋转角度（度）
     * @return 旋转后的新形状实例
     */
    public BlockShape rotateY(double degrees) {
        return rotate(Axis.Y, degrees);
    }

    /**
     * 绕 Z 轴（南北方向）旋转指定角度。
     *
     * @param degrees 旋转角度（度）
     * @return 旋转后的新形状实例
     */
    public BlockShape rotateZ(double degrees) {
        return rotate(Axis.Z, degrees);
    }

    /**
     * 平移形状（像素坐标系）。
     * <p>
     * 三个分量都为 0 时直接返回原实例（不可变共享，避免无意义的新分配）；
     * 平移是逐盒偏移，不改变盒的尺寸，与渲染期 {@code OffsetBakedModel}
     * 的整体顶点平移语义一致。
     * </p>
     *
     * @param dx X 轴平移量（像素）
     * @param dy Y 轴平移量（像素）
     * @param dz Z 轴平移量（像素）
     * @return 平移后的新形状实例；全零平移时返回原实例
     */
    public BlockShape translate(double dx, double dy, double dz) {
        if (dx == 0.0 && dy == 0.0 && dz == 0.0) {
            return this;
        }
        List<PixelBox> translatedBoxes = new ArrayList<>(boxes.size());
        for (PixelBox box : boxes) {
            translatedBoxes.add(PixelBox.of(
                    box.minX() + dx, box.minY() + dy, box.minZ() + dz,
                    box.maxX() + dx, box.maxY() + dy, box.maxZ() + dz));
        }
        return new BlockShape(translatedBoxes);
    }

    /**
     * 仅按给定轴构建旋转角度的正弦余弦，逐盒旋转后聚合为新形状。
     *
     * @param axis    旋转轴
     * @param degrees 旋转角度（度）
     * @return 旋转后的新形状实例
     */
    private BlockShape rotate(Axis axis, double degrees) {
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        List<PixelBox> rotatedBoxes = new ArrayList<>(boxes.size());
        for (PixelBox box : boxes) {
            rotatedBoxes.add(rotateBox(box, axis, cos, sin));
        }
        return new BlockShape(rotatedBoxes);
    }

    /**
     * 将单个像素盒的 8 个角点绕方块中心旋转，并取旋转结果的外接轴对齐盒。
     * <p>
     * 90° 整数倍旋转无精度损失；其它角度会因取外接盒而略微膨胀，
     * 这是体素引擎只能表达轴对齐盒所致，取舍是设计权衡而非缺陷。
     * </p>
     *
     * @param source 原始像素盒
     * @param axis   旋转轴
     * @param cos    旋转角余弦
     * @param sin    旋转角正弦
     * @return 旋转后重建的像素盒
     */
    private static PixelBox rotateBox(PixelBox source, Axis axis, double cos, double sin) {
        double[] min = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        double[] max = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (double x : new double[]{source.minX() - CENTER, source.maxX() - CENTER}) {
            for (double y : new double[]{source.minY() - CENTER, source.maxY() - CENTER}) {
                for (double z : new double[]{source.minZ() - CENTER, source.maxZ() - CENTER}) {
                    accumulateBounds(min, max, rotatePoint(x, y, z, axis, cos, sin));
                }
            }
        }
        return new PixelBox(
                min[0] + CENTER, min[1] + CENTER, min[2] + CENTER,
                max[0] + CENTER, max[1] + CENTER, max[2] + CENTER);
    }

    /**
     * 累积单个旋转后角点对整体外接盒范围的最小/最大值。
     *
     * @param min 各轴最小值累积数组 [x, y, z]
     * @param max 各轴最大值累积数组 [x, y, z]
     * @param point 当前角点坐标数组 [x, y, z]
     */
    private static void accumulateBounds(double[] min, double[] max, double[] point) {
        for (int i = 0; i < point.length; i++) {
            min[i] = Math.min(min[i], point[i]);
            max[i] = Math.max(max[i], point[i]);
        }
    }

    /**
     * 以方块中心为原点，将相对坐标点绕指定轴旋转。
     * <p>
     * 使用标准右手系旋转矩阵：
     * X 轴旋转 y-z 平面、Y 轴旋转 z-x 平面、Z 轴旋转 x-y 平面，
     * 与游戏渲染旋转（{@code RotationDecorator}）保持一致的角系含义。
     * </p>
     *
     * @param rx    相对中心的 X 坐标
     * @param ry    相对中心的 Y 坐标
     * @param rz    相对中心的 Z 坐标
     * @param axis  旋转轴
     * @param cos   旋转角余弦
     * @param sin   旋转角正弦
     * @return 旋转后的相对坐标数组 [x, y, z]
     */
    private static double[] rotatePoint(double rx, double ry, double rz, Axis axis, double cos, double sin) {
        return switch (axis) {
            case X -> new double[]{rx, ry * cos - rz * sin, ry * sin + rz * cos};
            case Y -> new double[]{rx * cos + rz * sin, ry, -rx * sin + rz * cos};
            case Z -> new double[]{rx * cos - ry * sin, rx * sin + ry * cos, rz};
        };
    }

    /**
     * 将全部像素盒合成为单个 VoxelShape（碰撞箱 / 选择箱共用同一份体积数据）。
     *
     * @return 合成后的体素形状
     */
    private static VoxelShape buildVoxelShape(List<PixelBox> pixelBoxes) {
        VoxelShape result = VoxelShapes.empty();
        for (PixelBox pixelBox : pixelBoxes) {
            result = VoxelShapes.union(result, pixelBox.toVoxelShape());
        }
        return result;
    }

    /**
     * 取本形状合成为的体素形状，既可用作碰撞箱也可用作选择箱。
     *
     * @return 不可变的 VoxelShape 实例
     */
    public VoxelShape toVoxelShape() {
        return voxelShape;
    }

    /**
     * 取组成形状的像素盒列表（防御性副本）。
     * <p>
     * 供形状精度分级（LOD）等派生逻辑读取原始盒集，
     * 返回副本防止外部修改内部不可变状态。
     * </p>
     *
     * @return 像素盒列表的不可修改副本
     */
    public List<PixelBox> boxes() {
        return boxes;
    }

    /** 内部旋转轴枚举，避免在公共 API 暴露实现细节。 */
    private enum Axis {
        X, Y, Z
    }
}