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
 * 物品栏显示自动缩放数据生成器（datagen 第三阶段）。
 * <p>
 * 自动扫描方块注册表中本模组命名空间下的 {@link CustomBlock}，
 * 读取其方块模型，计算所有元素的轴对齐包围盒（AABB）最大跨度，
 * 再以官方 {@code block/block.json} 的 GUI 显示为基准，
 * 推导适配的 {@code display.gui.scale} 写入物品模型。
 * </p>
 * <p>
 * 背景：Blockbench 导出的方块模型元素常超出标准 {@code [0,16]} 单位边界
 * （如公交站顶棚跨度达 48 单位）。若无 display 缩放（普通方块仅有 parent），
 * 物品栏会按模型原始尺寸无约束渲染，导致模型溢出到相邻格子。
 * </p>
 * <p>
 * 职责分离：
 * <ul>
 *     <li>{@link CustomBlockModelProvider} — 基础生成 blockstate 与基础物品模型</li>
 *     <li>{@link RoadSignsBlockDataProvider} — 路标类 gui_light / display 特化模板</li>
 *     <li>本类 — 按包围盒自动推导通用方块的 GUI 缩放，补齐 display 配置</li>
 * </ul>
 * </p>
 *
 * @see CustomBlockModelProvider
 * @see RoadSignsBlockDataProvider
 */
public class ItemDisplayScaleProvider extends FabricModelProvider {

	/** Gson 实例，用于格式化输出 JSON（缩进 2 空格） */
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** 官方 block/block.json 的 GUI 缩放基准（对应 16 单位标准模型） */
	private static final float GUI_SCALE_STANDARD = 0.625f;
	/** 标准方块模型单边长度（单位像素） */
	private static final float MODEL_EDGE_STANDARD = 16.0f;
	/** 官方 GUI 旋转（isometric 视角） */
	private static final float[] GUI_ROTATION = {30f, 225f, 0f};
	/** 官方 GUI 平移 */
	private static final float[] GUI_TRANSLATION = {0f, 0f, 0f};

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
	 * 自动扫描本模组方块，为无特化 display 的普通方块补齐自适应 GUI 缩放。
	 * <p>
	 * 规则：
	 * <ul>
	 *     <li>仅处理 {@link CustomBlock} 实例（与基础模型生成范围一致）</li>
	 *     <li>跳过 {@link RoadSignsBlock}——其 display 由硬编码模板决定，避免覆盖冲突</li>
	 *     <li>跳过 {@code src/main/resources} 中已手写的物品模型</li>
	 *     <li>跳过无有效包围盒的模型；代码构造的变体模型（如长椅木材变种）
	 *         <b>不由此跳过</b>——其包围盒由父基础模型回退计算（见
	 *         {@link #resolveInheritedBaseModelPath}）</li>
	 * </ul>
	 * 缩放公式：{@code scale = min(0.625, 0.625 * 16 / 最大跨度)}，
	 * 保证超界模型投影尺寸与官方标准方块一致，不再溢出相邻格子。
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

			float maxSpan = readBlockModelMaxSpan(block);
			if (maxSpan <= 0.0f) {
				continue;
			}

			float guiScale = Math.min(GUI_SCALE_STANDARD, GUI_SCALE_STANDARD * MODEL_EDGE_STANDARD / maxSpan);
			writeScaledItemModel(blockId, guiScale);
		}
	}

	// ==================== 包围盒计算 ====================

	/**
	 * 读取方块模型并计算所有元素 AABB 的最大跨度。
	 * <p>
	 * 仅统计 {@code elements} 数组中各元素的 {@code from}/{@code to} 包围盒：
	 * 若元素含角度非 0 的 {@code rotation}，则先对 8 个角点执行旋转
	 * 再合成该元素的实际 AABB，从而正确反映旋转后的外扩范围。
	 * </p>
	 *
	 * @param block 目标方块
	 * @return 最大跨度（x/y/z 最大值）；模型缺失或无可解析元素时返回 0
	 */
	private float readBlockModelMaxSpan(Block block) {
		Identifier blockId = Registries.BLOCK.getId(block);
		Path modelPath = resolveSourceBlockModelPath(blockId);
		if (!Files.exists(modelPath)) {
			// 代码构造的变体方块（无 JSON 文件，如长椅木材变种 bench01_acacia）：
			// 运行时由 BenchVariantModelResolver 以父继承方式拼接几何，
			// 几何源为「模型名去除最后一个 _ 分段」对应的父基础模型文件。
			// 此处回退读取该父模型计算包围盒，保持物品模型与普通方块风格统一。
			modelPath = resolveInheritedBaseModelPath(blockId);
			if (modelPath == null) {
				return 0.0f;
			}
		}

		try {
			JsonObject modelJson = GSON.fromJson(Files.readString(modelPath), JsonObject.class);
			JsonArray elements = modelJson.getAsJsonArray("elements");
			if (elements == null || elements.isEmpty()) {
				return 0.0f;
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
			return Math.max(spanX, Math.max(spanY, spanZ));
		} catch (Exception e) {
			// 单个模型解析失败不影响其它方块
			return 0.0f;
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
	 * 按官方基准写入带 GUI 自适应缩放的物品模型。
	 * <p>
	 * 结构：{@code parent} 指向方块模型 + {@code gui_light front} +
	 * {@code display.gui}（官方旋转/平移 + 计算所得缩放）。
	 * </p>
	 *
	 * @param blockId  方块注册表 Identifier
	 * @param guiScale 计算所得 GUI 缩放值
	 */
	private void writeScaledItemModel(Identifier blockId, float guiScale) {
		Identifier blockModelId = new Identifier(blockId.getNamespace(), "block/" + blockId.getPath());

		JsonObject root = new JsonObject();
		root.addProperty("parent", blockModelId.toString());
		root.addProperty("gui_light", "front");

		JsonObject display = new JsonObject();
		JsonObject gui = new JsonObject();
		gui.add("rotation", toJsonArray(GUI_ROTATION));
		gui.add("translation", toJsonArray(GUI_TRANSLATION));
		gui.add("scale", toJsonArray(
			new float[]{guiScale, guiScale, guiScale}));
		display.add("gui", gui);

		root.add("display", display);

		Path outputPath = dataOutput.resolvePath(DataOutput.OutputType.RESOURCE_PACK)
			.resolve(blockId.getNamespace()).resolve("models").resolve("item").resolve(blockId.getPath() + ".json");

		try {
			Files.createDirectories(outputPath.getParent());
			Files.writeString(outputPath, GSON.toJson(root));
		} catch (IOException e) {
			throw new RuntimeException("Failed to write scaled item model for " + blockId, e);
		}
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
	 * 父基础模型（{@code block/bench01}）。此处按命名约定逐段回退：
	 * {@code 父模型名 = 模型名去除末尾的 N 个 _ 分段}，木材名本身可能含下划线
	 * （如 {@code dark_oak}、{@code pale_oak}），因此从后往前不断削减
	 * {@code _} 分段，直到找到存在的父模型文件为止；全部落空则返回 {@code null}。
	 * </p>
	 *
	 * @param blockId 方块注册表 Identifier
	 * @return 存在的父基础模型 JSON 路径；无匹配时返回 {@code null}
	 */
	private Path resolveInheritedBaseModelPath(Identifier blockId) {
		String modelName = blockId.getPath();
		int separatorIndex = modelName.lastIndexOf('_');
		while (separatorIndex > 0) {
			String baseModelName = modelName.substring(0, separatorIndex);
			Path baseModelPath = sourceBlockModelPath(blockId.getNamespace(), baseModelName);
			if (Files.exists(baseModelPath)) {
				return baseModelPath;
			}
			separatorIndex = modelName.lastIndexOf('_', separatorIndex - 1);
		}
		return null;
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