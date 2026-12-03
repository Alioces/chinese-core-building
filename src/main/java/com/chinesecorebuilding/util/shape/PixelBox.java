package com.chinesecorebuilding.util.shape;

import com.chinesecorebuilding.util.BlockUtil;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

/**
 * 像素坐标系下的轴对齐盒。
 * <p>
 * 坐标均使用 Blockbench / 贴图基准的<b>像素</b>坐标（1 格 = 16 像素），
 * 与美术资源导出坐标完全一致，便于直接按贴图尺寸填写碰撞范围。
 * </p>
 * <p>
 * 允许盒超出 {@code [0, 16]} 范围（如路牌板面伸入邻格），
 * 构造时仅对倒置轴做交换归一化，保证各轴 {@code min <= max}。
 * </p>
 *
 * @param minX X 轴最小边界（像素）
 * @param minY Y 轴最小边界（像素）
 * @param minZ Z 轴最小边界（像素）
 * @param maxX X 轴最大边界（像素）
 * @param maxY Y 轴最大边界（像素）
 * @param maxZ Z 轴最大边界（像素）
 */
public record PixelBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

    /**
     * 紧凑构造器：对任意倒置的轴（min &gt; max）交换端值，保证各轴边界有序。
     */
    public PixelBox {
        // record 紧凑构造器内参数可重新赋值，因此直接对倒置端做交换归一化
        if (minX > maxX) {
            double tempX = minX;
            minX = maxX;
            maxX = tempX;
        }
        if (minY > maxY) {
            double tempY = minY;
            minY = maxY;
            maxY = tempY;
        }
        if (minZ > maxZ) {
            double tempZ = minZ;
            minZ = maxZ;
            maxZ = tempZ;
        }
    }

    /**
     * 便捷工厂方法，语义与直接构造一致。
     *
     * @param minX X 轴最小边界（像素）
     * @param minY Y 轴最小边界（像素）
     * @param minZ Z 轴最小边界（像素）
     * @param maxX X 轴最大边界（像素）
     * @param maxY Y 轴最大边界（像素）
     * @param maxZ Z 轴最大边界（像素）
     * @return 归一化后的像素盒
     */
    public static PixelBox of(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new PixelBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * 将当前像素盒转换为 Minecraft 的 {@link VoxelShape}（碰撞箱 / 选择箱共用）。
     *
     * @return 对应像素范围的方法体
     */
    public VoxelShape toVoxelShape() {
        return VoxelShapes.cuboid(
                BlockUtil.blockConstraint(minX),
                BlockUtil.blockConstraint(minY),
                BlockUtil.blockConstraint(minZ),
                BlockUtil.blockConstraint(maxX),
                BlockUtil.blockConstraint(maxY),
                BlockUtil.blockConstraint(maxZ));
    }
}