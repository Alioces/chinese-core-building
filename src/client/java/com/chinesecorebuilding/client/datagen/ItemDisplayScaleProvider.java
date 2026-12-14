package com.chinesecorebuilding.client.datagen;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import com.chinesecorebuilding.block.CustomBlock;
import com.chinesecorebuilding.block.roadSigns.RoadSignsBlock;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.data.DataOutput;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 物品模型统一展示数据生成器（datagen 第三阶段）。
 * <p>
 * 自动扫描方块注册表中本模组命名空间下的 {@link CustomBlock}，
 * 读取其方块模型，计算所有元素的轴对齐包围盒（AABB）最大跨度与几何中心，
 * 再以官方 {@code block/block.json} 的 display 为基准模板，
 * 生成 {@code gui}/{@code ground}/{@code fixed}/{@code thirdperson_righthand}/{@code firstperson_righthand}
 * 五档统一变换，保证所有普通方块的物品展示行为一致。
 * </p>
 * <p>
 * 背景：Blockbench 导出的方块模型元素常超出标准 {@code [0,16]} 单位边界
 * （如公交站顶棚跨度达 48 单位），且几何中心不一定落在 {@code (8,8,8)}。
 * 前者导致手持/物品栏无约束溢出（大模型直接遮挡视野），
 * 后者导致渲染时 {@code translate(-0.5)} 无法把模型中心对齐原点，绕原点旋转产生错位。
 * </p>
 * <p>
 * 统一逻辑：
 * <ul>
 *     <li>缩放：统一乘以 {@code min(1, 16/最大跨度)}，使超界模型投影尺寸与标准方块一致</li>
 *     <li>平移：叠加中心修正量 {@code Δ = -R·S·((C-8)/16)}，消除几何中心偏移引起的错位</li>
 *     <li>档位：五档全部使用官方穿透，左手档位依赖引擎自动镜像</li>
 * </ul>
 * 职责分离：
 * <ul>
 *     <li>{@link CustomBlockModelProvider} — 基础生成 blockstate 与基础物品模型</li>
 *     <li>{@link RoadSignsBlockDataProvider} — 路标类 gui_light / display 特化模板</li>
 *     <li>本类 — 按包围盒统一推导普通方块的完整 display 配置</li>
 * </ul>
 * </p>
 *
 * @see CustomBlockModelProvider
 * @see RoadSignsBlockDataProvider
 */
public class ItemDisplayScaleProvider extends FabricModelProvider {

	/** Gson 实例，用于格式化输出 JSON（缩进 2 空格） */
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** 标准方块模型单边长度（单位像素，16 像素 = 1 方块） */
	private static final float MODEL_EDGE_STANDARD = 16.0f;
	/** 标准方块模型几何中心坐标（单位像素） */
	private static final Vector3f MODEL_CENTER_STANDARD = new Vector3f(8.0f, 8.0f, 8.0f);

	// ---- 官方 block/block.json display 基准模板 ----

	/** 官方 GUI 档旋转（isometric 视角） */
	private static final float[] GUI_ROTATION = {30f, 225f, 0f};
	/** 官方 GUI 档平移 */
	private static final float[] GUI_TRANSLATION = {0f, 0f, 0f};
	/** 官方 GUI 档缩放基准（对应 16 单位标准模型） */
	private static final float GUI_SCALE_STANDARD = 0.625f;

	/** 官方 ground 档旋转 */
	private static final float[] GROUND_ROTATION = {0f, 0f, 0f};
	/** 官方 ground 档平移 */
	private static final float[] GROUND_TRANSLATION = {0f, 3f, 0f};
	/** 官方 ground 档缩放基准 */
	private static final float GROUND_SCALE_STANDARD = 0.25f;

	/** 官方 fixed 档旋转 */
	private static final float[] FIXED_ROTATION = {0f, 0f, 0f};
	/** 官方 fixed 档平移 */
	private static final float[] FIXED_TRANSLATION = {0f, 0f, 0f};
	/** 官方 fixed 档缩放基准 */
	private static final float FIXED_SCALE_STANDARD = 0.5f;

	/** 官方 thirdperson_righthand 档旋转 */
	private static final float[] THIRDPERSON_ROTATION = {75f, 45f, 0f};
	/** 官方 thirdperson_righthand 档平移 */
	private static final float[] THIRDPERSON_TRANSLATION = {0f, 2.5f, 0f};
	/** 官方 thirdperson_righthand 档缩放基准 */
	private static final float THIRDPERSON_SCALE_STANDARD = 0.375f;

	/** 官方 firstperson_righthand 档旋转 */
	private static final float[] FIRSTPERSON_ROTATION = {0f, 45f, 0f};
	/** 官方 firstperson_righthand 档平移 */
	private static final float[] FIRSTPERSON_TRANSLATION = {0f, 0f, 0f};
	/** 官方 firstperson_righthand 档缩放基准 */
	private static final float FIRSTPERSON_SCALE_STANDARD = 0.4f;

	/** 模型包围盒信息（单位像素）。 */
	private record ModelBounds(float maxSpan, float centerX, float centerY, float centerZ) {}

	/** 元素 8 个角点的局部坐标组合（0/1 对应 from/to 各轴） */
	private static final int[][] CORNER_MASK = {
		{0, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, 0, 1},
		{1, 1, 0}, {1, 0, 1}, {0, 1, 1}, {1, 1, 1}
	};

	/** 各旋转轴方向向量 */
	private static final Vector3f AXIS_X = new Vector3f(1.0f, 0.0f, 0.0f);
	private static final Vector3f AXIS_Y = new Vector3f(0.0f, 1.0f, 0.0f);
	private static final Vector3f AXIS_Z = new Vector3f(0.0f, 0.0f, 1.0f);

	/** Fabric 数据输出接口，用于解析 generated 输出路径 */
	private final FabricDataOutput dataOutput;

	/**
	 * 构造函数。
	 *
	 * @param output Fabric 数据生成器输出接口
	 */
	public ItemDisplayScaleProvider(FabricDataOutput output) {
		super(output);
		this.dataOutput = output;
	}

	/**
	 * 覆盖默认名称 "Model Definitions"，避免与其它模型 provider 冲突。
	 */
	@Override
	public String getName() {
		return "Item Display Auto-Scale Models";
	}

	/**
	 * Blockstate 生成占位——由 {@link CustomBlockModelProvider} 统一处理。
	 */
	@Override
	public void generateBlockStateModels(BlockStateModelGenerator generator) {
		// 无需操作
	}

	/**
	 * 自动扫描本模组方块，为无特化 display 的普通方块生成统一物品模型。
	 * <p>
	 * 规则：
	 * <ul>
	 *     <li>仅处理 {@link CustomBlock} 实例（与基础模型生成范围一致）</li>
	 *     <li>跳过 {@link RoadSignsBlock}——其 display 由硬编码模板决定，避免覆盖冲突</li>
	 *     <li>跳过 {@code src/main/resources} 中已手写的物品模型</li>
	 *     <li>代码构造的变体模型（如长椅木材变种）的包围盒由父基础模型回退计算
	 *         （见 {@link #resolveInheritedBaseModelPath}）；父模型也无法解析时
	 *         优雅降级为标准方块基准，保证每个物品模型都具备完整 display</li>
	 * </ul>
	 * 展示逻辑：以官方 {@code block/block.json} 五档 display 为基准模板，
	 * 每档缩放乘以 {@code min(1, 16/最大跨度)} 保证超界模型投影一致，
	 * 每档平移叠加中心修正量消除几何中心偏移导致的错位
	 * （详见 {@link #writeUnifiedItemModel}）。
	 * </p>
	 *
	 * @param generator 物品模型生成器（本类直接写文件，未使用）
	 */
	@Override
	public void generateItemModels(ItemModelGenerator generator) {
		for (Block block : Registries.BLOCK) {
			Identifier blockId = Registries.BLOCK.getId(block);
			if (!blockId.getNamespace().equals(ChineseCoreBuildingMod.MOD_ID)) {
				continue;
			}
			if (!(block instanceof CustomBlock)) {
				continue;
			}
			if (block instanceof RoadSignsBlock) {
				continue;
			}
			if (hasHandwrittenItemModel(blockId)) {
				continue;
			}

			ModelBounds bounds = readBlockModelBounds(block);
			if (bounds == null) {
				// 优雅降级：无法从模型或父模型计算实际包围盒时（模型缺失/无有效元素），
				// 回退到标准方块基准（16 单位、中心 8,8,8），仍生成完整五档 display，
				// 避免物品模型退回「仅 parent 无 display」的残缺状态。
				bounds = new ModelBounds(
					MODEL_EDGE_STANDARD,
					MODEL_CENTER_STANDARD.x,
					MODEL_CENTER_STANDARD.y,
					MODEL_CENTER_STANDARD.z);
			}

			writeUnifiedItemModel(blockId, bounds);
		}
	}

	// ==================== 包围盒计算 ====================

	/**
	 * 读取方块模型并计算所有元素 AABB 的最大跨度与几何中心。
	 * <p>
	 * 仅统计 {@code elements} 数组中各元素的 {@code from}/{@code to} 包围盒：
	 * 若元素含角度非 0 的 {@code rotation}，则先对 8 个角点执行旋转
	 * 再合成该元素的实际 AABB，从而正确反映旋转后的外扩范围。
	 * 最终以所有元素的并集包围盒计算最大跨度和几何中心（均为模型像素坐标）。
	 * </p>
	 *
	 * @param block 目标方块
	 * @return 包围盒信息；模型缺失或无可解析元素时返回 {@code null}
	 */
	private ModelBounds readBlockModelBounds(Block block) {
		Identifier blockId = Registries.BLOCK.getId(block);
		Path modelPath = resolveSourceBlockModelPath(blockId);
		if (!Files.exists(modelPath)) {
			// 代码构造的变体方块（无 JSON 文件，如长椅木材变种 bench01_acacia）：
			// 运行时由 BenchVariantModelResolver 以父继承方式拼接几何，
			// 几何源为「模型名去除最后一个 _ 分段」对应的父基础模型文件。
			// 此处回退读取该父模型计算包围盒，保持物品模型与普通方块风格统一。
			modelPath = resolveInheritedBaseModelPath(blockId);
			if (modelPath == null) {
				return null;
			}
		}

		try {
			JsonObject modelJson = GSON.fromJson(Files.readString(modelPath), JsonObject.class);
			JsonArray elements = modelJson.getAsJsonArray("elements");
			if (elements == null || elements.isEmpty()) {
				return null;
			}

			float minX = Float.MAX_VALUE;
			float minY = Float.MAX_VALUE;
			float minZ = Float.MAX_VALUE;
			float maxX = -Float.MAX_VALUE;
			float maxY = -Float.MAX_VALUE;
			float maxZ = -Float.MAX_VALUE;

			for (JsonElement elementElement : elements) {
				JsonObject element = elementElement.getAsJsonObject();
				if (!element.has("from") || !element.has("to")) {
					continue;
				}

				float[] from = readVec3(element.getAsJsonArray("from"));
				float[] to = readVec3(element.getAsJsonArray("to"));
				// 旋转信息（角度非 0 时逐角点绕轴心变换计算真实 AABB）。
				// Blockbench 元素绕自身 rotation.origin 旋转，因此需先平移到轴心、旋转、再平移回来。
				Quaternionf rotation = parseElementRotation(element);
				Vector3f origin = parseElementRotationOrigin(element);
				boolean rotated = !rotation.equals(new Quaternionf());

				for (int[] mask : CORNER_MASK) {
					Vector3f corner = new Vector3f(
						mask[0] == 0 ? from[0] : to[0],
						mask[1] == 0 ? from[1] : to[1],
						mask[2] == 0 ? from[2] : to[2]);
					if (rotated) {
						corner.sub(origin).rotate(rotation).add(origin);
					}

					minX = Math.min(minX, corner.x);
					minY = Math.min(minY, corner.y);
					minZ = Math.min(minZ, corner.z);
					maxX = Math.max(maxX, corner.x);
					maxY = Math.max(maxY, corner.y);
					maxZ = Math.max(maxZ, corner.z);
				}
			}

			float spanX = maxX - minX;
			float spanY = maxY - minY;
			float spanZ = maxZ - minZ;
			float maxSpan = Math.max(spanX, Math.max(spanY, spanZ));
			// 所有元素退化（from == to）或缺失坐标时无法计算有效包围盒，
			// 返回 null 以跳过该方块，避免后续 16/maxSpan 触发除零或无穷缩放
			if (maxSpan <= 0.0f) {
				return null;
			}
			float centerX = (minX + maxX) / 2.0f;
			float centerY = (minY + maxY) / 2.0f;
			float centerZ = (minZ + maxZ) / 2.0f;
			return new ModelBounds(maxSpan, centerX, centerY, centerZ);
		} catch (Exception e) {
			// 单个模型解析失败不影响其它方块
			return null;
		}
	}

	/**
	 * 解析元素的 rotation 字段为四元数。
	 * <p>
	 * Blockbench 导出的方块模型元素常包含 {@code rotation}（角度/轴/原点），
	 * 若角度为 0 则返回恒等四元数，角点无需旋转。
	 * Blockbench 旋转约定为绕轴正向逆时针（与 Minecraft 渲染一致）。
	 * </p>
	 *
	 * @param element 模型元素 JSON
	 * @return 旋转四元数（angle 为 0 时为恒等）
	 */
	private Quaternionf parseElementRotation(JsonObject element) {
		if (!element.has("rotation")) {
			return new Quaternionf();
		}

		JsonObject rotation = element.getAsJsonObject("rotation");
		if (!rotation.has("angle")) {
			return new Quaternionf();
		}

		float angle = rotation.get("angle").getAsFloat();
		if (angle == 0.0f) {
			return new Quaternionf();
		}

		Vector3f axis = switch (rotation.get("axis").getAsString()) {
			case "x" -> AXIS_X;
			case "y" -> AXIS_Y;
			default -> AXIS_Z;
		};
		return new Quaternionf().rotationAxis((float) Math.toRadians(angle), axis);
	}

	/**
	 * 解析元素 rotation 字段的轴心原点。
	 * <p>
	 * Blockbench 元素旋转围绕 {@code rotation.origin} 进行；
	 * 缺失时回退到世界原点（等效于不附加平移量）。
	 * </p>
	 *
	 * @param element 模型元素 JSON
	 * @return 旋转轴心坐标
	 */
	private Vector3f parseElementRotationOrigin(JsonObject element) {
		if (!element.has("rotation")) {
			return new Vector3f();
		}

		JsonObject rotation = element.getAsJsonObject("rotation");
		if (!rotation.has("origin")) {
			return new Vector3f();
		}

		float[] origin = readVec3(rotation.getAsJsonArray("origin"));
		return new Vector3f(origin[0], origin[1], origin[2]);
	}

	/**
	 * 解析长度为 3 的 JSON 数组为 float 数组。
	 *
	 * @param array JSON 数组（[x, y, z]）
	 * @return float 数组
	 */
	private float[] readVec3(JsonArray array) {
		return new float[]{
			array.get(0).getAsFloat(),
			array.get(1).getAsFloat(),
			array.get(2).getAsFloat()
		};
	}

	// ==================== 物品模型写出 ====================

	/**
	 * 按官方模板写入五档统一的物品模型。
	 * <p>
	 * 结构：{@code parent} 指向方块模型 + {@code gui_light front} +
	 * {@code display}（gui/ground/fixed/thirdperson_righthand/firstperson_righthand 五档）。
	 * </p>
	 * <p>
	 * 每个档位的处理逻辑一致：
	 * <ul>
	 *     <li>缩放 = 官方基准缩放 × {@code adaptScale}。
	 *         其中 {@code adaptScale = min(1, 16/最大跨度)}，
	 *         使超界模型（如公交站顶棚）的投影尺寸与标准方块一致。</li>
	 *     <li>平移 = 官方基准平移 + 中心修正量。
	 *         中心修正量用于抵消 {@code ItemRenderer} 统一追加的
	 *         {@code translate(-0.5,-0.5,-0.5)} 在几何中心偏离 {@code (8,8,8)}
	 *         时产生的旋转错位（详见 {@link #computeCenterFix}）。</li>
	 * </ul>
	 * </p>
	 *
	 * @param blockId 方块注册表 Identifier
	 * @param bounds  模型包围盒信息（最大跨度 + 几何中心）
	 */
	private void writeUnifiedItemModel(Identifier blockId, ModelBounds bounds) {
		Identifier blockModelId = new Identifier(blockId.getNamespace(), "block/" + blockId.getPath());

		float adaptScale = Math.min(1.0f, MODEL_EDGE_STANDARD / bounds.maxSpan());

		JsonObject root = new JsonObject();
		root.addProperty("parent", blockModelId.toString());
		root.addProperty("gui_light", "front");

		JsonObject display = new JsonObject();
		display.add("gui", createDisplayEntry(
			GUI_ROTATION, GUI_TRANSLATION, GUI_SCALE_STANDARD, adaptScale, bounds));
		display.add("ground", createDisplayEntry(
			GROUND_ROTATION, GROUND_TRANSLATION, GROUND_SCALE_STANDARD, adaptScale, bounds));
		display.add("fixed", createDisplayEntry(
			FIXED_ROTATION, FIXED_TRANSLATION, FIXED_SCALE_STANDARD, adaptScale, bounds));
		display.add("thirdperson_righthand", createDisplayEntry(
			THIRDPERSON_ROTATION, THIRDPERSON_TRANSLATION, THIRDPERSON_SCALE_STANDARD, adaptScale, bounds));
		display.add("firstperson_righthand", createDisplayEntry(
			FIRSTPERSON_ROTATION, FIRSTPERSON_TRANSLATION, FIRSTPERSON_SCALE_STANDARD, adaptScale, bounds));

		root.add("display", display);

		Path outputPath = dataOutput.resolvePath(DataOutput.OutputType.RESOURCE_PACK)
			.resolve(blockId.getNamespace()).resolve("models").resolve("item").resolve(blockId.getPath() + ".json");

		try {
			Files.createDirectories(outputPath.getParent());
			Files.writeString(outputPath, GSON.toJson(root));
		} catch (IOException e) {
			throw new RuntimeException("Failed to write unified item model for " + blockId, e);
		}
	}

	/**
	 * 创建单个 display 变换条目（基准模板 + 自适应缩放 + 中心修正）。
	 *
	 * @param baseRotation    官方基准旋转 [x, y, z]（度）
	 * @param baseTranslation 官方基准平移 [x, y, z]
	 * @param baseScale       官方基准缩放（对应 16 单位标准模型）
	 * @param adaptScale      按模型最大跨度的自适应缩放因子
	 * @param bounds          模型包围盒信息（几何中心用于错位修正）
	 * @return JSON 对象
	 */
	private JsonObject createDisplayEntry(float[] baseRotation, float[] baseTranslation,
										  float baseScale, float adaptScale, ModelBounds bounds) {
		float finalScale = baseScale * adaptScale;
		float[] centerFix = computeCenterFix(baseRotation, finalScale, bounds);

		JsonObject entry = new JsonObject();
		entry.add("rotation", toJsonArray(baseRotation));
		entry.add("translation", toJsonArray(new float[]{
			baseTranslation[0] + centerFix[0],
			baseTranslation[1] + centerFix[1],
			baseTranslation[2] + centerFix[2]
		}));
		entry.add("scale", toJsonArray(new float[]{finalScale, finalScale, finalScale}));
		return entry;
	}

	/**
	 * 计算模型错位的平移修正量。
	 * <p>
	 * {@code ItemRenderer} 渲染物品时在 display 变换后统一追加
	 * {@code translate(-0.5,-0.5,-0.5)}（方块单位，等价 8 像素），
	 * 其目的是把标准模型中心 {@code (8,8,8)} 对齐到原点再旋转缩放。
	 * 超界模型的几何中心 {@code C} 偏离 {@code (8,8,8)} 时，经过该平移后
	 * 中心仍不在原点，绕原点旋转便产生可视错位。
	 * </p>
	 * <p>
	 * 修正思路：在 display 平移中预先补偿 {@code Δ = -R·S·((C-8)/16)}，
	 * 其中 {@code R} 为档位旋转、{@code S} 为该档最终缩放。这样最终变换后
	 * 模型中心恰好落在官方基准平移位置，与标准方块展示行为完全一致。
	 * 旋转与缩放均先在模型自身局部空间执行，再被基准平移定位，
	 * 因此修正量与基线平移无关，可直接相加。
	 * </p>
	 *
	 * @param rotation   档位旋转 [x, y, z]（度）
	 * @param finalScale 该档最终缩放值
	 * @param bounds     模型包围盒信息（几何中心）
	 * @return 平移修正量 [x, y, z]
	 */
	private float[] computeCenterFix(float[] rotation, float finalScale, ModelBounds bounds) {
		// 几何中心相对标准中心的偏差（像素）换算为方块单位
		Vector3f offset = new Vector3f(
			bounds.centerX() - MODEL_CENTER_STANDARD.x,
			bounds.centerY() - MODEL_CENTER_STANDARD.y,
			bounds.centerZ() - MODEL_CENTER_STANDARD.z);
		offset.div(MODEL_EDGE_STANDARD);
		offset.mul(finalScale);

		// 与 Transformation.apply 相同的方式构造旋转四元数（X→Y→Z 欧拉角）
		Quaternionf quat = new Quaternionf().rotationXYZ(
			(float) Math.toRadians(rotation[0]),
			(float) Math.toRadians(rotation[1]),
			(float) Math.toRadians(rotation[2]));
		offset.rotate(quat);

		return new float[]{-offset.x, -offset.y, -offset.z};
	}

	/**
	 * 将 float 数组转换为 JSON 数组。
	 *
	 * @param values 浮点数组
	 * @return JSON 数组
	 */
	private JsonArray toJsonArray(float[] values) {
		JsonArray array = new JsonArray();
		for (float v : values) {
			array.add(v);
		}
		return array;
	}

	// ==================== 路径解析 ====================

	/**
	 * 解析源资源目录中方块模型的 JSON 路径。
	 * <p>
	 * 方块模型由 Blockbench 导出并维护在 {@code src/main/resources}，
	 * 不受 datagen generated 缓存清理影响。
	 * </p>
	 *
	 * @param blockId 方块注册表 Identifier
	 * @return 方块模型 JSON 路径
	 */
	private Path resolveSourceBlockModelPath(Identifier blockId) {
		return sourceBlockModelPath(blockId.getNamespace(), blockId.getPath());
	}

	/**
	 * 构建源资源目录中方块模型 JSON 的完整路径。
	 *
	 * @param namespace 命名空间（模组 ID）
	 * @param modelName 模型文件名（不含 {@code .json} 后缀，如 {@code "bench01_acacia"}）
	 * @return 方块模型 JSON 路径
	 */
	private Path sourceBlockModelPath(String namespace, String modelName) {
		Path generatedRoot = dataOutput.resolvePath(DataOutput.OutputType.RESOURCE_PACK);
		Path projectRoot = generatedRoot.getParent().getParent().getParent().getParent();

		return projectRoot
			.resolve("src").resolve("main").resolve("resources").resolve("assets")
			.resolve(namespace)
			.resolve("models").resolve("block")
			.resolve(modelName + ".json");
	}

	/**
	 * 解析代码构造变体方块的父基础模型路径。
	 * <p>
	 * 无 JSON 文件的变体模型（如 {@code block/bench01_acacia}）运行时由
	 * {@code BenchVariantModelResolver} 构造，几何继承自命名前缀对应的
	 * 父基础模型（{@code block/bench01}）。此处按命名约定逐段回退。
	 * </p>
	 * <p>
	 * 支持两种变种命名模式（按优先级逐层尝试，哪一侧命中存在的基础文件即返回）：
	 * <ul>
	 *   <li>数字顺序直接拼接：公交站系列变种名无分隔符，如 {@code bus_stop_roof02} →
	 *       {@code bus_stop_roof}、{@code bus_stop_notice_board02} →
	 *       {@code bus_stop_notice_board}、{@code bus_stop_pole01} → {@code bus_stop_pole}。
	 *       优先去除尾部数字段，可精确命中父模型（避免 _ 剥离先命中无关前缀）；</li>
	 *   <li>下划线拼接：木材/序号系列如 {@code bench01_acacia} → {@code bench01}、
	 *       {@code notice_board_01_1} → {@code notice_board_01}。木材名本身可能含下划线
	 *       （如 {@code dark_oak}、{@code pale_oak}），因此需从后往前不断削减
	 *       {@code _} 分段直到命中存在的文件。</li>
	 * </ul>
	 * 两种模式都是逐层削减的，全部落空则返回 {@code null}。
	 * </p>
	 *
	 * @param blockId 方块注册表 Identifier
	 * @return 存在的父基础模型 JSON 路径；无匹配时返回 {@code null}
	 */
	private Path resolveInheritedBaseModelPath(Identifier blockId) {
		String namespace = blockId.getNamespace();
		String prefix = blockId.getPath();
		while (!prefix.isEmpty()) {
			// 模式一：去除尾部数字段（公交站系列无分隔符拼接，如 bus_stop_roof02 → bus_stop_roof）
			String digitStripped = stripTrailingDigits(prefix);
			Path digitPath = digitStripped == null ? null : sourceBlockModelPath(namespace, digitStripped);
			if (digitPath != null && Files.exists(digitPath)) {
				return digitPath;
			}

			// 模式二：去除末尾 _ 分段（木材/序号系列，木材名可能含下划线需逐段削减）
			int separatorIndex = prefix.lastIndexOf('_');
			if (separatorIndex <= 0) {
				break;
			}
			String prefixStripped = prefix.substring(0, separatorIndex);
			Path prefixPath = sourceBlockModelPath(namespace, prefixStripped);
			if (Files.exists(prefixPath)) {
				return prefixPath;
			}
			prefix = prefixStripped;
		}
		return null;
	}

	/**
	 * 去除字符串尾部由数字组成的分段（变种序号后缀）。
	 * <p>
	 * 用于公交站系列无分隔符直接拼接的变种名（如 {@code bus_stop_roof02}）。
	 * </p>
	 *
	 * @param name 变种模型名
	 * @return 去除尾部数字段后的前缀；无尾部数字或全为数字时返回 {@code null}
	 */
	private String stripTrailingDigits(String name) {
		int index = name.length();
		while (index > 0 && Character.isDigit(name.charAt(index - 1))) {
			index--;
		}
		// 无尾部数字（index == length）或无可用前缀（index == 0）时不削减
		if (index == name.length() || index == 0) {
			return null;
		}
		return name.substring(0, index);
	}

	/**
	 * 检查 {@code src/main/resources} 中是否已存在该方块的手写物品模型。
	 * <p>
	 * 存在手写模型说明该物品由人工维护，datagen 不应自动覆盖。
	 * </p>
	 *
	 * @param blockId 方块注册表 Identifier
	 * @return 若物品模型 JSON 已存在返回 {@code true}
	 */
	private boolean hasHandwrittenItemModel(Identifier blockId) {
		Path generatedRoot = dataOutput.resolvePath(DataOutput.OutputType.RESOURCE_PACK);
		Path projectRoot = generatedRoot.getParent().getParent().getParent().getParent();

		Path itemModelPath = projectRoot
			.resolve("src").resolve("main").resolve("resources").resolve("assets")
			.resolve(blockId.getNamespace())
			.resolve("models").resolve("item")
			.resolve(blockId.getPath() + ".json");

		return Files.exists(itemModelPath);
	}
}