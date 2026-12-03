package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;

/**
 * 井盖方块。
 * <p>
 * 有方向的街道地面方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力，
 * 其中 Layered 声明 CUTOUT 渲染层以支持圆形镂空区域。
 * </p>
 * <p>
 * 一个类注册 manhole_cover01/02/03 三个实例，共用方块行为。
 * </p>
 * <p>
 * 静态贴图方案：实现 {@link StatefulTextureProvider}，在模型加载阶段将
 * 构造时指定的贴图路径写入模型纹理表，实现在注册方块时直接指定该模型
 * 使用的贴图，无需依赖尚未完成的动态渲染管线。
 * </p>
 */
public class ManholeCoverBlock extends StreetBlock implements StatefulTextureProvider {

    /** 模型中主纹理变量的名称（如 "1" 或 "2"，不带 # 前缀）。 */
    private final String textureVariable;

    /** 该方块静态使用的贴图路径（如 chinese-core-building:block/manhole_cover01）。 */
    private final String texturePath;

    /**
     * 构造函数。
     *
     * @param settings        方块属性配置
     * @param textureVariable 模型中主纹理变量名（三个井盖模型不统一：01 用 "1"，02/03 用 "2"）
     * @param texturePath     该方块使用的贴图路径（带命名空间）
     */
    public ManholeCoverBlock(Settings settings, String textureVariable, String texturePath) {
        super(settings);
        this.textureVariable = textureVariable;
        this.texturePath = texturePath;
    }

    /**
     * 返回井盖的选择箱（选中高亮轮廓），使用平铺活板门预设，贴地薄板。
     * <p>
     * 预设厚度为 3 像素（与原版活板门一致），x/z 占满整格，模拟盖在地面的井盖。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 平铺活板门预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.TRAPDOOR_HORIZONTAL.toVoxelShape();
    }

    /**
     * 返回井盖的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 平铺活板门预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.TRAPDOOR_HORIZONTAL.toVoxelShape();
    }

    /**
     * 返回静态贴图覆盖处理器。
     * <p>
     * 除主纹理变量外同时覆盖 particle 变量，使方块破坏/掉落粒子贴图与主贴图一致。
     * 由于是静态指定，所有 BlockState 均返回同一映射。
     * </p>
     *
     * @return 返回 {@code #主纹理变量} 与 {@code #particle} 到目标贴图的映射
     */
    @Override
    public TextureOverrideHandler getTextureOverrideHandler() {
        return (state) -> Map.of(
                "#" + textureVariable, texturePath,
                "#particle", texturePath
        );
    }
}