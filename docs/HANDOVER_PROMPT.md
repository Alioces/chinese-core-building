# 项目交接提示词

> 本文件用于向接手项目的开发者（或 AI）完整交代架构、约定与陷阱。

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 项目交接提示词（架构与约定速查） |
| **编写时间** | 2026-10-31 |
| **最近修订** | 2026-12-15 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核，与现有方块/客户端代码同步；§4.1/§4.4/§6/§7/§9 已补充碰撞箱/选择箱形状系统（`ShapeProvider`/`ShapeDetail`）与街道块统一算形基类（`ModelShapeStreetBlock`）、`ShapeResolver` 变种回退；§4.4 已补充消防栓族与护柱状态自计算下沉条目（消防栓族基类 `FireHydrantBlock` 内聚静态 `isFireHydrantBelow`，原 `FireHydrantType` 接口已移除；`SiameseConnectionBlock` / `FireHydrantBollardBlock`）；§4.4 已同步 `Monitor01Block` 右键交互（实现 `Interactive`，`getInteraction()` 右键循环切换头朝向，`Monitor01Head.next()` 枚举循环）；§4.4 已同步 `BusStopPoleBlock` 空手右键交互（继承 `StreetBlock`、不再自动邻居连接，`getInteraction()` 按玩家方位写入 `LEFT`/`RIGHT`，同侧再击收回）；§4.4 已同步 `BusStopSignBlock` 默认文字行位置（z 限定 0.3，x/y 不做限定） |

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.13 | 2026-12-15 | Alioces | `BusStopSignBlock` 默认文字行位置调整：`DEFAULT_TEXT_Z` 由 1.01 改为 0.3（z 限定，贴合站牌板面），x/y 不做限定（`DEFAULT_TEXT_X` 0.5 / `DEFAULT_TEXT_Y` 0.7 起按 `LINE_SPACING` 逐行叠放）；位置经 `getDefaultLinePosition` 三端同源（方块播种 / GUI 新增行 / GUI 补空行）；§4.4 方块表条目同步 |
| v1.12 | 2026-12-15 | Alioces | `BusStopPoleBlock` 停止自动邻居连接改为空手右键交互：继承 `StreetBlock`（原继承 `AbstractLineConnectingBlock`），实现 `Interactive`（`getInteraction()` 按玩家相对方位点积写入 `LEFT`/`RIGHT`，同侧再击收回，手持物品返回 `PASS`）；blockstate left/right 映射约定不变；§4.4 方块表与 §6 形状接入说明同步 |
| v1.0 | 2026-10-31 | Alioces | 初始编写 |
| v1.1 | 2026-12-02 | Alioces | 修正 JDK 说明（17→21 统一）；更新长椅系列连接/贴图修复状态；补充 blockstate left/right 映射约定；补充 §7.10 模型标识解析陷阱 |
| v1.2 | 2026-12-03 | Alioces | 长椅系列：bench01 right 端头改用独立端头贴图（左右端头几何镜像共用贴图）；26 个木材变种物品模型删除手写 JSON 改由数据生成统一输出（ItemDisplayScaleProvider 自动缩放，父模型回退兼容 dark_oak/pale_oak 双下划线命名） |
| v1.3 | 2026-12-04 | Alioces | 街道设施性能优化：接口图 Offset 返回类型修正为 `float[]`；`Offset.getOffset` 零分配（默认 `ZERO_OFFSET` + 朝向查找表）；`StreetBlock` FACING_SHAPE_CACHE 形状缓存与 `buildFacingOffsetTable`；`EmergencyTelephoneBoothBlock` outline/collision 缓存消除掉刻 |
| v1.4 | 2026-12-08 | Alioces | 文字渲染热路径性能优化（像素级不变）：`TextBlockRenderer` 按 BlockState 缓存装饰器链（`chainCache` computeIfAbsent，免每帧链重建）并改用 `getLineCount()` 判空；`TextDecorator` 新增套字体 / 发光排版 LRU 缓存（各 128 条）与静态旋转四元数 `FACE_OUTSIDE_ROTATION` |
| v1.5 | 2026-12-13 | Alioces | 普通方块物品模型五档统一展示：`ItemDisplayScaleProvider` 从仅补 `display.gui` 缩放升级为按官方 block/block.json 五档基准生成完整 display（gui/ground/fixed/thirdperson/firstperson）；新增 `ModelBounds`（最大跨度+几何中心）、`computeCenterFix` 中心修正与 `writeUnifiedItemModel`；统一缩放 `min(1, 16/最大跨度)` 解决大模型遮挡视野，路标类特化逻辑保持不变 |
| v1.6 | 2026-12-14 | Alioces | 纹理变种批量注册（同几何·异贴图）与样式接管修复：`TextureVariantRegistry.registerAll()` 批量注册 14 个独立变种方块（bench03/04 序号、公交站×5、告示板01×2、盲道×2、`utility_pole_ground`），复用基础方块类 + 静态纹理覆盖构造函数；纹理变量常量与基础模型 JSON 一一对应、覆盖映射单点定义供注册与模型解析同源复用；`BenchVariantModelResolver` 代码构造空 elements 父继承子模型（parent 继承几何、自有 textureMap 承载覆盖）；§7.10 `resolveBlock` 升级 `stripRightmostSegment()` 双分隔符（`-`/`_`）逐段回退，连接变体与变种名分段统一命中；`ItemDisplayScaleProvider.resolveInheritedBaseModelPath` 双模式父模型回退（先剥尾部数字段适配公交站拼接命名，再剥 `_` 分段适配序号命名）+ 标准方块基准优雅降级，杜绝「仅 parent 无 display」残缺状态 |
| v1.7 | 2026-12-14 | Alioces | 补充碰撞箱/选择箱形状系统：§4.1 接口层次图收录 `ShapeProvider`/`ShapeDetail`；§4.4 现有方块表新增 `EmergencyTelephoneBoothBlock`（ofModel 解析 + 碰撞档位 FULL + 按状态缓存）与 `Monitor01Block`（ShapePreset.HEAD 预设）条目；§6 新增方块流程补充形状接入三选一与按状态缓存步骤；§9 关键文件速查新增 `properties/shape/` 与 `util/shape/` 数据层条目 |
| v1.8 | 2026-12-14 | Alioces | 街道块模型自动算形与形状变种回退：新增 §4.4 表外说明（`ModelShapeStreetBlock` 统一接线基类，9 个街道方块+公交站柱一键算形，消除 8 份重复样板）；§6 新增方块流程补充「继承统一基类」为接入首选；§7 新增 §7.12 形状变种回退与资源目录陷阱（`ShapeResolver.parseFallbackParent` 服务端同款回退、`src/main/generated` 纳入 main 资源目录的必要性）；§9 新增 `block/street/ModelShapeStreetBlock.java`；`BusStopPoleBlock` 独立接入 ofModel 移除 ShapePreset.POST |
| v1.11 | 2026-12-15 | Alioces | `Monitor01Block` 新增右键交互：实现 `Interactive` 接口（覆写 `getInteraction()` 返回 `BlockInteraction` 处理器），`Monitor01Head.next()` 枚举循环切换头朝向（center→front→left→right→center），状态仅在服务端写入、模型变体由 blockstate multipart 切换；§4.4 方块表同步 |
| v1.10 | 2026-12-15 | Alioces | 消防栓族判定收敛到方块类：按 YAGNI 反对过度架构原则删除接口 `FireHydrantType`，`isFireHydrantBelow` 静态方法移入消防栓族基类 `FireHydrantBlock`、判定逻辑改为 `instanceof FireHydrantBlock`（基类与三通连接器等子类自动命中）；`FireHydrantBollardBlock` / 三通继承链改用 `FireHydrantBlock.isFireHydrantBelow`；§4.4/§7.13 同步 |
| v1.9 | 2026-12-15 | Alioces | 消防设施类别与护柱状态自计算下沉：`Offset` 明确「偏移只由方块状态决定」约束、不新增世界感知方法（两条渲染管线始终仅调用 `getOffset(BlockState)`）；新增 `FireHydrantType` 消防类别标记接口（Marker + 静态 `isFireHydrantBelow`）；`FireHydrantBlock` 实现标记接口，`SiameseConnectionBlock` 改继承 `FireHydrantBlock`；`FireHydrantBollardBlock` 新增下沉属性 `SUNK`、放置/邻居更新阶段自计算写入，`getOffset(BlockState)` 按状态返回整块下沉偏移（dy=-1）与 `getCollisionShape`（下沉态返回空碰撞箱）；§4.4 新增消防相关条目与「邻居依赖偏移 → 状态自计算」表外说明；§7 新增 §7.13 状态自计算范式 |

---

## 1. 项目概述

| 项目 | 说明 |
|------|------|
| **名称** | chinese-core-building（中核建设） |
| **平台** | Minecraft Java Edition 1.20.1 + Fabric Loader 0.16+ |
| **JDK** | 21+（loom 1.17-SNAPSHOT 要求 Gradle JVM ≥ 21；本机系统默认 Java 17 不满足，实测使用 IntelliJ JBR 25 运行 Gradle/datagen 成功） |
| **简介** | 面向中式建筑主题的装饰性方块模组，通过"方块声明接口"的方式驱动模型渲染、放置行为、交互逻辑，消除客户端硬编码 `instanceof` 判断 |

### 1.1 模组 ID

```java
// 项目唯一标识，贯穿所有注册表、日志、翻译键
ChineseCoreBuildingMod.MOD_ID = "chinese-core-building"
```

### 1.2 入口点

```jsonc
// fabric.mod.json
{
  "main":   "com.chinesecorebuilding.ChineseCoreBuildingMod",    // 服务端
  "client": "com.chinesecorebuilding.client.ChineseCoreBuildingClient", // 客户端
  "fabric-datagen": "com.chinesecorebuilding.client.ChineseCoreBuildingDataGenerator" // 数据生成
}
```

> 数据生成需要在 `build.gradle` 中开启：
> ```gradle
> fabricApi {
>     configureDataGeneration {
>         client = true  // datagen 入口位于 client 源集，需显式开启
>     }
> }
> ```
> 运行 `gradlew runDatagen` 生成资源到 `src/main/generated`。
>
> ⚠️ `src/main/generated` 必须由 `build.gradle` 显式纳入 main 资源集（`sourceSets.main.resources.srcDirs += 'src/main/generated'`），
> 否则生成的 blockstate 进不了运行时 classpath，导致 `ShapeResolver` 读不到 blockstate、
> 系列变种出现无碰撞箱 / 无法选中的问题（详见 §7.12）。

---

## 2. 项目设计方向

### 2.1 核心设计原则

> **方块只声明能力（通过接口），客户端统一扫描接口并自动注册**

新增一个方块类型时**不改任何客户端代码**，只需：

1. 创建 `XxxBlock extends CustomBlock`
2. 声明 `implements Rotatable, Layered, SubModelProvider, ...`
3. 编写 blockstate JSON、模型 JSON

### 2.2 开闭原则落地

| 原则 | 实现 |
|------|------|
| 对扩展开放 | 新增方块 = 新建类 + `implements` 接口 |
| 对修改封闭 | 客户端管线不改，`ChineseCoreBuildingClient` 不改 |
| 单一职责 | `CustomBlock` 只做分派；接口自带 default 实现；客户端 Plugin 只做渲染注册 |

### 2.3 反对的实践

- ❌ `if (block instanceof XxxBlock)` 硬编码 —— 改用接口扫描
- ❌ 方块类写样板 `getPlacementState` / `appendProperties` —— 交给接口 default 方法
- ❌ 客户端类跨包依赖服务端具体类型 —— 客户端只依赖接口

---

## 3. Fabric splitEnvironmentSourceSets 规则（务必理解！）

### 3.1 源码集分割

```gradle
// build.gradle
loom {
    splitEnvironmentSourceSets()  // ← 这条语句分离 main / client
}
```

效果：

```
src/
├── main/java/    ← 仅含服务端逻辑，编译时无法访问 client/ 下的任何类
└── client/java/  ← 可自由引用 main/java/ 中的所有类（单向依赖）
```

**main → client 是单向的**：`main/` 的代码不能 `import` 任何 `client/` 的代码，反之可以。

### 3.2 什么放在 main

| 可以 | 不可以 |
|------|--------|
| Block 类、BlockEntity 类 | `MinecraftClient` |
| 接口定义（Rotatable、Directional...） | `BakedModel`、`BakedModelSpec` |
| 枚举（RenderLayerType） | `RenderLayer`、`ModelLoadingPlugin` |
| 工具类（PlacementBehavior、AnchorPoint...） | `BlockEntityRendererFactories` |
| 网络 Payload | GUI、Screen |

### 3.3 什么放在 client

| 可以 | 不可以 |
|------|--------|
| 模型插件（*Plugin.java） | — |
| BakedModel 实现（*BakedModel.java） | — |
| Renderer（TextBlockRenderer） | — |
| Screen / GUI | — |
| datagen | — |

### 3.4 跨源集通信方案

如果服务端需要在特定时机通知客户端做某事（如打开 GUI），使用 **Fabric 事件钩子**：

```java
// client/ 中注册回调，监听服务端事件
UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
    // 客户端代码可以访问 BlockState、BlockPos 等 main 中的类型
    // 但 main 中不能写这段代码——它依赖 UseBlockCallback（client API）
});
```

这是 Fabric 的标准"服务端触发 → 客户端响应"模式。

---

## 4. 类的组合逻辑

### 4.1 接口层次图

```mermaid
%%{init: {'classDiagram': {'curve': 'linear'}}}%%
classDiagram
    class Block {
        <<Minecraft>>
    }

    class PlacementBehavior {
        <<interface, util 包, 放置后处理>>
    }
    class Rotatable {
        <<interface>>
        onPlace: with(ROTATION, ...)
    }
    class Directional {
        <<interface>>
        onPlace: with(FACING, ...) overrides
    }
    class Axial {
        <<interface>>
        onPlace: with(AXIS, ...) overrides
    }
    class Connectable {
        <<interface>>
        updateConnection: 四方向动态连接挂钩
    }
    class LineConnectable {
        <<interface>>
        updateConnection: 左右侧动态连接挂钩
        leftDirection / rightDirection
    }

    class ModelBakeDecorator {
        <<interface, 空标记, 装饰阶段>>
    }
    class SubModelProvider
    class StatefulTextureProvider
    class LightEmissive
    class AnimatableModel
    class MultiBlockCoordinator
    class SignTextProvider {
        <<interface>>
        文字层渲染 (需 +BlockEntityProvider)
    }
    class DynamicModelDecorator {
        <<interface, 延迟求值标记>>
    }

    class ModelWorldTransformer {
        <<interface, 空标记, 变换阶段>>
    }
    class Offset {
        <<interface>>
        +getOffset(BlockState) → float[3]
        ZERO_OFFSET: 共享空偏移常量
    }

    class Layered {
        <<interface>>
        +getRenderLayerType()
    }
    class Interactive {
        <<interface>>
        +getInteraction()
    }
    class GuiInteractive {
        <<interface>>
        +getGuiType() / getGuiTitle() / canOpenGui() / onGuiOpened()
    }
    class OffsetFunction {
        <<@FunctionalInterface>>
    }
    class BlockInteraction {
        <<@FunctionalInterface>>
    }
    class ShapeProvider {
        <<interface, 形状系统>>
        +getShape(BlockState) → BlockShape
        +ofPreset(ShapePreset) / ofModel(): 静态工厂
    }
    class ShapeDetail {
        <<interface, 形状系统>>
        +getCollisionLod() → ShapeLod (默认 SIMPLE)
        +getOutlineLod() → ShapeLod (默认 FULL)
    }

    Block <|-- PlacementBehavior
    Block <|-- ModelBakeDecorator
    Block <|-- ModelWorldTransformer
    Block <|-- Layered
    Block <|-- Interactive
    Block <|-- OffsetFunction
    Block <|-- BlockInteraction
    Block <|-- ShapeProvider
    Block <|-- ShapeDetail

    PlacementBehavior <|-- Rotatable
    Rotatable <|-- Directional
    Rotatable <|-- Axial
    Directional <|-- LineConnectable
    PlacementBehavior <|-- Connectable

    ModelBakeDecorator <|-- SubModelProvider
    ModelBakeDecorator <|-- StatefulTextureProvider
    ModelBakeDecorator <|-- LightEmissive
    ModelBakeDecorator <|-- AnimatableModel
    ModelBakeDecorator <|-- MultiBlockCoordinator
    ModelBakeDecorator <|-- SignTextProvider
    ModelBakeDecorator <|-- DynamicModelDecorator

    ModelWorldTransformer <|-- Rotatable
    ModelWorldTransformer <|-- Offset

    Interactive <|-- GuiInteractive
```

### 4.2 CustomBlock —— 唯一的调度中枢

```java
public class CustomBlock extends Block {
    // ① 放置分派
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockState state = super.getPlacementState(ctx);
        if (this instanceof PlacementBehavior behavior) {
            state = behavior.onPlace(state, ctx);  // Rotatable / Directional 提供实现
        }
        return state;
    }

    // ② 交互分派
    @Override
    public ActionResult onUse(...) {
        if (this instanceof Interactive interactive) {
            BlockInteraction handler = interactive.getInteraction();
            if (handler != null) return handler.interact(...);
            if (interactive.blocksDefaultInteraction()) return ActionResult.CONSUME;
        }
        return super.onUse(...);
    }
}
```

**要点**：
- `CustomBlock` 只知道 `PlacementBehavior` 和 `Interactive` 两个通用接口，不感知 `Directional`、`Rotatable` 等具体类型
- 具体逻辑完全归接口所有，每个接口的 `default` 方法实现自己的职责
- 新增能力 = 新增接口 + CustomBlock 补一行 `instanceof` 检查，零样板代码

### 4.3 客户端模型管线 —— 两阶段 + 插件链 + 装饰器

```mermaid
flowchart TD
    REG["ModelPluginRegistry.registerAll()"]

    REG --> DEC["Phase.DECORATOR（先注册 → 内层）"]
    DEC --> TBM["TextBakedModel ← SignTextProvider 方块"]

    REG --> BRIDGE["registerBakeChainBridge()\nDECORATOR 和 TRANSFORMER 之间"]
    BRIDGE --> SUB["SubModelBakedModel ← ModelBakeDecorator 方块"]
    SUB --> PLUGINS["内部执行 5 个 Plugin 链\nSubModelComposer → DynamicTexture\n→ AnimationController → Emissive\n→ MultiBlockCoordinator"]

    REG --> TRANS["Phase.TRANSFORMER（后注册 → 外层）"]
    TRANS --> ROT["RotationBakedModel ← Rotatable / Directional 方块"]
    TRANS --> OFF["OffsetBakedModel ← Offset 方块"]

    REG --> FINAL["最终包装顺序（从外到内）\nOffset(Rotation(Text(SubModel(原模型))))"]
```

**装饰器管线（UnifiedRenderPipelineRegistry）**：

```mermaid
flowchart LR
    A["OffsetDecorator(100)"] --> B["RotationDecorator(0)"]
    B --> C["TextDecorator(-500)"]
    C --> D["SubModelDecorator(-1000)"]
    D --> E["原始模型"]
```

TextDecorator 由 TextBlockRenderer 自行创建（持有 TextRenderer），内部固定绕 Y 轴旋转 180° 使文字面向外部玩家。
BlockEntityRenderer 管线通过 `createBlockEntityChain()` 获取完整装饰器链。

> **文字渲染热路径缓存（2026-12-08）**：
> - `TextBlockRenderer` 用 `Map<BlockState, Function> chainCache`（`ConcurrentHashMap.computeIfAbsent`）按方块状态缓存组装好的装饰器链，
>   不再每帧每方块重建 ArrayList/排序/lambda；渲染入口用 `getLineCount()` 判空，链尾基础函数固定为 `renderTextFromContext` 方法引用（消除重复 `getLines()`）。
> - `TextDecorator` 用同步 LRU 缓存（上限 128）缓存跨帧稳定的中间产物：`applyDefaultFont` 套字体结果（免每帧每行 `Text.copy()`）与发光行 `wrapLines(Integer.MAX_VALUE)` 排版结果（免完整排版）。
>   旋转四元数统一复用静态常量 `FACE_OUTSIDE_ROTATION`。
> - 这些缓存只消除每帧重复的分配与计算，不改变任何顶点生成参数，**像素级输出与改造前一致**；
>   修改文字渲染管线时注意保持该缓存语义（键 = 方块状态 / 文本内容，均为不可变）。

> **注意两条管线的包装方向相反**：BakedModel 管线用降序包装（`pushTransform` 后进先出），BER 管线用升序包装（`MatrixStack` 右乘）。
> 两者排序规则相同（优先级升序），但包装方向相反才能得到一致的最终矩阵 `T(offset) * R(angle)`。
> 若 BER 侧误用降序，偏移向量会被旋转扭曲，导致文字与模型分离（详见 apiWiki.md 第 5 章）。

**静态 vs 动态分流**：

```java
// 方块实现 DynamicModelDecorator → 动态路径（渲染时按 BlockState 计算子模型/贴图/发光）
// 未实现 DynamicModelDecorator → 静态路径（烘焙时预计算，零渲染时开销）
```

### 4.4 现有方块及其组合

| 方块 | 实现的接口 | 展示的能力 |
|------|-----------|-----------|
| `RotatableBlock` | `Rotatable` | 16 角度旋转 + 自动 placement |
| `RotatableSignBlock` | `Rotatable` | 旋转 + 自定义形状 |
| `RoadSignsBlock` | `Directional, Layered, Offset` | 4 方向 + CUTOUT 渲染 + 空间偏移（纯装饰路标，无文字） |
| `SingleLineRoadSignBlock` | 继承 `RoadSignsBlock` + `GuiInteractive, BlockEntityProvider, SignTextProvider` | 路标 + 单行文字编辑（GUI 含 XYZ 位置框）。当前 `width_limit`、`weight_limit`、`height_limit`、`axle_weight_limit`、`km_h_and_no_entry` 均使用此类 |
| `WineCabinetBlock` | `Directional, SubModelProvider, StatefulTextureProvider, LightEmissive, AnimatableModel, Layered` | 全能力展示：动态贴图 + 发光 + 动画。子模型部分已废弃 ⚠️ |
| `TestSignBlock` | `Directional, Layered, GuiInteractive, BlockEntityProvider, SignTextProvider` | 文字渲染 + GUI 交互（公共文字功能参考实现，`multi_line`） |
| `StreetBlock` | `Directional, Layered, Offset` | 街道设施方块统一基类（朝向 + CUTOUT + 偏移）。内置面向缓存：`buildFacingOffsetTable` 静态偏移查找表工具 + 按 (ShapePreset, FACING) 缓存的 `FACING_SHAPE_CACHE` 旋转后形状，子类实现零分配偏移 + 零重复形状重建 |
| `EmergencyTelephoneBoothBlock` | 继承 `StreetBlock` + `ShapeProvider, ShapeDetail` | 应急电话亭：`ShapeProvider.ofModel()` 从 blockstate/模型 JSON 自动解析几何；`getCollisionLod()` 显式覆盖为 `FULL` 保留中空结构（默认 SIMPLE 会抹平门洞镂空）；按 BlockState 缓存 outline/collision 最终体素形状（`OUTLINE_SHAPE_CACHE` / `COLLISION_SHAPE_CACHE`），Y 轴 +6 像素抬升与渲染偏移一致 |
| `Monitor01Block` | 继承 `StreetBlock` + `Interactive` | 监控摄像头：直接以 `ShapePreset.HEAD.toVoxelShape()` 作为碰撞/选择箱（头颅关于 Y 轴对称，各朝向共用），"选得到即碰得到"最轻量接线；实现 `Interactive`，`HEAD` 枚举属性（`EnumProperty<Monitor01Head>`）+ `getInteraction()` 右键循环切换头朝向（`Monitor01Head.next()`：center→front→left→right→center），状态仅在服务端写入、模型变体由 blockstate multipart 切换 |
| `FireHydrantBlock` | 继承 `StreetBlock`（消防栓族基类） | 消防栓基类：内聚静态方法 `isFireHydrantBelow`（`instanceof FireHydrantBlock` 判定，覆盖本类及全部子类），供护柱等玩法按族统一识别 |
| `SiameseConnectionBlock` | 继承 `FireHydrantBlock` | 消防三通连接器：以 `FireHydrantBlock` 为父类（而非直接继承 StreetBlock），作为其子类自动归入消防栓族，无需任何标记即可作为护柱「下方消防方块」参与偏移判定 |
| `FireHydrantBollardBlock` | 继承 `FireHydrantBlock` | 消防栓护柱：新增下沉状态属性 `SUNK`，在放置 / 下方邻居更新阶段用 `FireHydrantBlock.isFireHydrantBelow` 自计算并写入状态；`getOffset(BlockState)` 仅按状态返回整块下沉 `{0, -1, 0}` 或共享零偏移、`getCollisionShape` 下沉态返回 `VoxelShapes.empty()`（顶部不保留碰撞箱）；独立放置时零偏移 + 默认碰撞箱。渲染热路径不访问世界 |
| `ModelShapeStreetBlock` | 抽象基类，继承 `StreetBlock` + `ShapeProvider, ShapeDetail` | 街道设施「模型自动算形」统一接线基类：内置 `MODEL_SHAPE = ofModel()`、全局 `OUTLINE/COLLISION_SHAPE_CACHE`（ConcurrentHashMap，BlockState 含方块引用天然隔离）与 `toFacingShape`（先 `rotateY` 再按 `getOffset` 格→16 像素 `translate`，与渲染期 Rotation→Offset 顺序严格一致）；子类继承即一键算形，详见 §6「接入方式」 |
| `BenchBlock` | 继承 `AbstractLineConnectingBlock` + `Layered` | 轴向左右连接长椅。`bench01`/`bench02`/`bench03` 三个 ID 共享本类，模型变体经 blockstate multipart 选择。blockstate 映射约定：`left=true → *-right`、`right=true → *-left`（几何左右与玩家语义互换，详见 §7.10） |
| `BusStopPoleBlock` | 继承 `StreetBlock` + `Interactive` + `ShapeProvider, ShapeDetail` | 公交站柱：不再自动邻居连接，改为空手右键交互——`getInteraction()` 返回 `BlockInteraction`，服务端按玩家相对方块的水平方位写入 `LEFT`/`RIGHT`（点积比较左/右手侧方向，同侧再击收回），支架横杆朝向玩家伸出；手持物品时返回 `PASS` 放行放置。blockstate 沿用同一 left/right 映射约定；继承 `StreetBlock` 但未走 `ModelShapeStreetBlock`，手动接入 `ofModel()` 自动算形（全局状态缓存 + 按朝向旋转，无偏移），移除原 `ShapePreset.POST` 硬编码 |
| `Bench04Block` | 继承 `StreetBlock` | 独立长椅（无连接能力），对应 `bench04` |
| `BusStopNoticeBoardBlock` | 继承 `ModelShapeStreetBlock` | 公交站公告牌（模型自动算形） |
| `BusStopRoofBlock` | 继承 `ModelShapeStreetBlock` | 公交站顶棚（模型自动算形，覆写 `getOffset` 对齐渲染偏移） |
| `BusStopRoofBracketBlock` | 继承 `ModelShapeStreetBlock` | 公交站顶棚支架（模型自动算形，覆写 `getOffset` 对齐渲染偏移） |
| `BusStopSignBlock` | 继承 `ModelShapeStreetBlock` + `GuiInteractive, BlockEntityProvider, SignTextProvider` | 公交站牌：多行文字编辑（`multi_line`）+ 模型自动算形。默认文字行位置 z 限定 0.3（贴合站牌板面；x/y 不做限定，沿 0.5/0.7 基准逐行按 `LINE_SPACING` 堆叠），位置经 `getDefaultLinePosition` 三端同源下发（方块播种 / GUI「+ 添加」 / GUI 补空行） |
| `CurbBlock` | 继承 `ModelShapeStreetBlock` | 马路牙子（模型自动算形） |
| `ParkingFeeQrCodeBlock` | 继承 `ModelShapeStreetBlock` | 停车缴费二维码牌（模型自动算形） |
| `ElectricalBoxBlock` | 继承 `ModelShapeStreetBlock` | 配电箱3（模型自动算形） |
| `StreetLampPoleBlock` | 继承 `ModelShapeStreetBlock` | 路灯杆（模型自动算形，覆写 `getOffset` 对齐渲染偏移） |
| `NoticeBoardBlock` | 继承 `ModelShapeStreetBlock` | 告示板系列（模型自动算形） |
| `DoorPlateBlock` | 继承 `StreetBlock` | 门牌号 |
| `TactilePavingBlock` | 继承 `StreetBlock` | 盲道 |
| `GrassPaverBlock` | `Layered` | 植草砖（CUTOUT 平面） |
| `ManholeCoverBlock` | `Layered` | 井盖（CUTOUT 平面） |
| `SimpleTextSignBlock` | `Directional, Layered, GuiInteractive, BlockEntityProvider, SignTextProvider` | 简化文字方块（`simple` GUI，无 XYZ 位置框） |
| `SingleLineSignBlock` | `Directional, Layered, GuiInteractive, BlockEntityProvider, SignTextProvider` | 单行文字方块（`single_line` GUI） |

**表外说明**

- **消防栓族判定（基类收敛）**：消防设施族以 `FireHydrantBlock` 为基类（原 `FireHydrantType` 接口按 YAGNI 已删除），判定统一走基类内聚的静态方法 `FireHydrantBlock.isFireHydrantBelow`（内部 `instanceof FireHydrantBlock`，三通连接器等子类自动命中），玩法功能勿在方块类里散落 `instanceof` 具体子类判断。
- **邻居依赖偏移/形状 → 状态自计算**：偏移接口只接收 `BlockState`，需要"按邻居方块决定"的偏移/碰撞（如护柱是否下沉）由方块在<b>放置 / 邻居更新</b>阶段把判定结果写入自身状态属性（参考 `FireHydrantBollardBlock#SUNK`），渲染偏移与碰撞箱按状态读取——结果成为 `BlockState` 的纯函数，天然可纳入任何「按 BlockState 缓存」的形状/偏移缓存（如 `ModelShapeStreetBlock` 的状态缓存）。渲染期禁止查询世界，保持热路径零世界依赖。 |

---

## 5. 渲染管线技术方案与当前状态

> 完整技术报告见：[RENDERING_PIPELINE_PROPOSAL.md](./RENDERING_PIPELINE_PROPOSAL.md)

### 5.1 管线分层

```mermaid
flowchart TD
    L0["Layer 0 (main) 接口声明\nRotatable, Directional, SubModelProvider..."]
    L1["Layer 1 (main) 函数式处理器\nSubModelHandler, TextureOverrideHandler..."]
    L2["Layer 2 (main) 数据容器\nBakedModelSpec, BakeContext, AnchorPoint"]
    L3["Layer 3 (client) 插件链\n5 个 ModelBakePlugin，按优先级执行"]
    L4["Layer 4 (client) 后处理\nSubModelBakedModel, RotationBakedModel, DecoratorBakedModel(基类)..."]
    L5["Layer 5 (client) 装饰器管线\nUnifiedRenderPipelineRegistry + 装饰器链"]

    L0 --> L1 --> L2 --> L3 --> L4 --> L5
```

### 5.2 两阶段时序

```mermaid
flowchart TD
    subgraph Bake["Bake 阶段: ModelBakePluginRegistry.bakeChain(block, defaultState, spec)"]
        direction LR
        SM["SubModelComposer(-1000)"] --> DT["DynamicTexture(-900)"]
        DT --> ANIM["Animation(-500)"]
        ANIM --> EMV["Emissive(-400)"]
        EMV --> MB["MultiBlock(100)"]
    end

    subgraph AfterBake["After-Bake 阶段: ModelPluginRegistry.registerAll()"]
        D1["DECORATOR 层: SubModelBakedModel + TextBakedModel（内层）"]
        D2["TRANSFORMER 层: RotationBakedModel + OffsetBakedModel（外层）"]
        D3["最终: Offset(Rotation(Text/SubModel(Original)))"]
    end

    subgraph Decorator["装饰器管线: UnifiedRenderPipelineRegistry.initialize()"]
        direction LR
        D_OFF["OffsetDecorator"] --> D_ROT["RotationDecorator"]
        D_ROT --> D_TXT["TextDecorator (TextBlockRenderer 自行创建)"]
    end

    Bake --> AfterBake --> Decorator
```

### 5.3 装饰器管线架构

**背景**：原有 BakedModel 管线和 BlockEntityRenderer 管线的变换逻辑各自独立实现，存在代码重复和变换不一致的风险。

**方案**：采用装饰器设计模式，统一两条渲染管线：

```
pipeline/
├── api/                          # 装饰器接口
│   ├── UnifiedRenderDecorator    # 统一接口 + Priority 枚举
│   ├── BakedModelDecorator       # BakedModel 管线接口
│   └── BlockEntityDecorator      # BlockEntity 管线接口
├── context/                      # 渲染上下文
│   ├── BakedModelContext         # emitBlockQuads 参数封装
│   └── BlockEntityRendererContext # BlockEntityRenderer 参数封装
├── decorator/                    # 装饰器实现
│   ├── OffsetDecorator           # 偏移变换
│   ├── RotationDecorator         # 旋转变换
│   ├── TextDecorator             # 文字渲染
│   ├── SubModelDecorator         # 子模型渲染
│   └── SubModelRendererBase      # 子模型公共基类
└── UnifiedRenderPipelineRegistry # 注册中心
```

**后处理包装器重构**：`OffsetBakedModel` 和 `RotationBakedModel` 继承 `DecoratorBakedModel<D>` 基类，消除约 60 行重复代码。

**子模型渲染重构（⚠️ 已废弃）**：`SubModelDecorator` 和 `SubModelBakedModel` 共享 `SubModelRendererBase` 基类，消除约 150 行重复代码。子模型功能在 Sodium + Indium 环境下存在面剔除异常，已于 2026-11-08 标记为 `@Deprecated`，仅保留供 vanilla 环境测试。

详见 [RENDERING_PIPELINE_PROPOSAL.md §7](./RENDERING_PIPELINE_PROPOSAL.md#7-装饰器模式重构)。

### 5.4 静态/动态分流

```mermaid
flowchart TD
    CHK{"方块实现了\nDynamicModelDecorator?"}
    CHK -->|YES| DYN["动态路径\n插件存储 handler 引用，渲染时按实际 BlockState 求值"]
    CHK -->|NO| STA["静态路径\n插件立即调用 handler 写入 BakedModelSpec\n⚠️ 使用 defaultState，所有状态的模型完全相同！"]
```

### 5.5 已完成 ✅ vs 待完成 🚧

| 组件 | 状态 | 说明 |
|------|:----:|------|
| 6 个函数式处理器 | ✅ | SubModelHandler, TextureOverrideHandler, EmissiveHandler, AnimationHandler, MultiBlockHandler, ModelBakeHandler |
| 6 个能力接口 | ✅ | 见 §4.1 接口层次图 |
| AnchorPoint + Transform | ✅ | Vec3d position/rotation + float scale |
| BakeContext + BakedModelSpec | ✅ | spec 含 5 个 deferred* 字段 |
| ModelBakePluginRegistry + 5 Plugin | ✅ | 优先级链完整，静态/动态分流逻辑已实现 |
| SubModelBakedModel | ⚠️ | 已标记 @Deprecated，Sodium/Indium 下存在面剔除异常 |
| RotationBakedModel + OffsetBakedModel | ✅ | getRotationAngle / getOffset |
| TextBakedModel | ✅ | SignTextProvider |
| DynamicModelDecorator 标记 | ✅ | ModelPluginRegistry 根据此标记分流 |
| **DynamicTextureBakedModel** | 🚧 | handler 已存入 spec，但缺少渲染时消费方 |
| **EmissiveBakedModel** | 🚧 | handler 已存入 spec，但缺少渲染时消费方 |
| **MultiBlock BakedModel** | 🚧 | 接口 + Plugin 已有，缺 BakedModel |

### 5.6 当前架构阻塞点 🔴

> 以下三个 handler 已通过 Plugin 正确存入 `BakedModelSpec.deferred*` 字段，但 `SubModelBakedModel.getQuads()` 仅消费了 `deferredSubModelHandler`，纹理和发光 handler 暂存未读取。

| 阻塞点 | 影响 | 优先级 |
|--------|------|:------:|
| 缺少 DynamicTextureBakedModel | 状态驱动的贴图切换不可用（如 LIT=true → stone→stone_bricks） | 🔴 P0 |
| 缺少 EmissiveBakedModel | 状态驱动的发光等级不可用（如 LIT=true → emissive 15） | 🔴 P0 |
| 缺少 MultiBlock BakedModel | 多方块模型合并不可见 | 🟡 P2 |
| 子模型 Sodium/Indium 兼容 | SubModelBakedModel/SubModelDecorator 在 Sodium+Indium 下存在面剔除异常，已标记 @Deprecated | 🔴 P0 |

### 5.7 技术方案与实现的已知差异

| 差异 | 方案 | 实际 | 影响 |
|------|------|------|------|
| AnchorPoint 预定义常量 | `AnchorPoint.BOTTLE_SLOT_1` | 无预定义常量，需手动 `new` | 缺少开箱即用的锚点库 |
| bake 使用 defaultState | 文档未强调 | `bakeChain(block, block.getDefaultState(), spec)` | 静态路径所有状态共享同一模型 |
| DynamicModelDecorator 必要性 | 未明确要求测试方块实现 | 是实现状态驱动渲染的唯一途径 | 若忘记实现，LIT 等属性变更不会产生视觉效果 |
| MultiBlockHandler 的 World 参数 | 传入 World 实例 | bake 阶段 World 为 null | 只能在渲染时求值，与 bake 阶段语义冲突 |

### 5.8 实施路线图

```
Phase 1 (P0) 补齐消费方
  ├─ DynamicTextureBakedModel → 渲染时调用 deferredTextureOverrideHandler
  ├─ EmissiveBakedModel       → 渲染时调用 deferredEmissiveHandler
  └─ 集成到 ModelPluginRegistry DECORATOR 阶段

Phase 2 (P1) 测试方块
  ├─ TestWineCabinetBlock      → glass + oak_planks 子模型
  ├─ TestLightBulbBlock        → LIT 切换 stone/stone_bricks + 发光
  └─ TestGearBlock             → AnimationHandler 逐帧旋转

Phase 3 (P2) 缓存与优化
  ├─ 模型实例缓存 → 避免重复加载 UnbakedModel
  ├─ Quad 缓存    → 静态块跳过重复 bake
  └─ ✅ 已完成：街道块形状/偏移缓存
     ├─ Offset.getOffset 零分配：默认共享 ZERO_OFFSET，子类预构建按朝向查找表
     └─ StreetBlock FACING_SHAPE_CACHE + EmergencyTelephoneBoothBlock outline/collision 缓存（消除 root.tick 掉刻）

Phase 4 (P3) MultiBlock
  └─ MultiBlock BakedModel → 扫描相邻方块合并顶点
```

---

## 6. 新增方块的标准流程

假设要新增一个"展示架"方块：

```
1. 创建 ShowcaseBlock extends CustomBlock
      implements Directional, SubModelProvider, Layered

2. 声明 AnchorPoint 和 SubModelHandler:
      @Override
      public List<AnchorPoint> getAnchors() { return List.of(new AnchorPoint(0.5, 0.2, 0.5, "item")); }
      @Override
      public SubModelHandler getSubModelHandler() { return (state, spec) -> spec.withSubModel(identifier("showcase_item")); }

3. 注册方块:
      ChineseCoreBuildingBlocks.SHOWCASE = register("showcase", new ShowcaseBlock(...), group);

4. 创建 blockstate JSON 和模型 JSON:
      assets/chinese-core-building/blockstates/showcase.json
      assets/chinese-core-building/models/block/showcase_base.json

5. 客户端 零代码改动——Layered 自动注册 RenderLayer，Directional 自动应用旋转，
   SubModelProvider 自动加载子模型
```

需要碰撞箱/选择箱时（**可选**，不写则采用方块默认整格箱）：

```
6. 形状接入（三选一；街道设施方块首选继承 ModelShapeStreetBlock）:
      ★ 首选：继承 ModelShapeStreetBlock（街道设施统一接线基类）
          自带 ShapeProvider.ofModel() + 全局 OUTLINE/COLLISION_SHAPE_CACHE +
          先 rotateY 后按 getOffset 平移的 toFacingShape，继承即一键算形；
          按需覆写 getOffset（渲染偏移/旋转补偿对齐）与 getCollisionLod()（中空保留 FULL）
      ★ 不经过 ModelShapeStreetBlock 的方块：
          手动实现 ShapeProvider + ShapeDetail，复用「ofModel + 全局状态缓存 + 按朝向旋转」
          范式（参考 BusStopPoleBlock：继承 StreetBlock 但手动接线；连接链 AbstractLineConnectingBlock
          不经过 StreetBlock 链，走同一手动范式）
      a. 轻量预设：直接调用 ShapePreset 模板，
           getOutlineShape / getCollisionShape 返回 ShapePreset.XXX.toVoxelShape()
           （如 Monitor01Block 共用 ShapePreset.HEAD）
      b. 语义声明：实现 ShapeProvider.ofPreset(ShapePreset)，
           在 getShape(BlockState) 返回默认姿态几何，形状方法中按需旋转/平移
      c. 模型自动解析：实现 ShapeProvider.ofModel()（ShapeResolver 从 blockstate/模型 JSON
           聚合几何，与渲染一致）；结构关键程度高时同时实现 ShapeDetail
           覆写 getCollisionLod()（默认 SIMPLE，中空结构如电话亭需 FULL）

7. 形状按 BlockState 缓存（继承 ModelShapeStreetBlock 已内置全局缓存；其余参考
   EmergencyTelephoneBoothBlock 的 OUTLINE/COLLISION_SHAPE_CACHE、StreetBlock 的
   FACING_SHAPE_CACHE），避免热路径每查询重建 VoxelShape 造成掉刻

8. 系列变种（无独立模型 JSON）无需额外形状代码——ShapeResolver 缺模型文件时自动按
   「形状后缀剥离 + 逐段前缀回退」取基础模型几何（见 §7.12）
```

---

## 7. 常见陷阱

### 7.1 main 不能引用 client 类

```java
// ❌ main 中这样写会编译失败
import net.minecraft.client.MinecraftClient;

// ✅ 需要在 main 中触发客户端行为的正确方式：
// 使用 Fabric API 的 ObjectShare 或网络包间接通知 client
```

### 7.2 接口 default 方法被类方法屏蔽

```java
// ❌ 不能这样做——Block.getPlacementState() 始终优先于接口 default 方法
interface Directional {
    default BlockState getPlacementState(ItemPlacementContext ctx) { ... }
}

// ✅ 正确做法：使用独立命名的挂钩 + CustomBlock 显式分派
interface PlacementBehavior {
    BlockState onPlace(BlockState baseState, ItemPlacementContext ctx);
}
// CustomBlock.getPlacementState 调用 behavior.onPlace(...)
```

### 7.3 模型包装顺序 = Fabric 注册顺序

```java
// 先注册的 = 内层包装，后注册的 = 外层包装
ModelPluginRegistry.register(Phase.DECORATOR, ...);   // 内层
ModelPluginRegistry.register(Phase.TRANSFORMER, ...); // 外层
// 最终: Transformer(Decorator(Original))
```

### 7.4 渲染上下文在插件注册时不可用

```java
// ❌ 在 register() 回调中获取 RenderContext/MinecraftClient
// ✅ 在 BakedModel.getQuads() / emitBlockQuads() 中获取
```

### 7.5 Fabric 面片发射规范

```java
// ✅ 正确：通过 QuadEmitter 提交面片
emitter.fromVanilla(quad, material, side).emit();

// ❌ 错误（已废弃）：
context.fallbackConsumer().accept(quad);  // 参数类型不匹配
```

### 7.6 BlockState / World 在 main 包中可用

```java
// main 包中的接口可以安全使用这些 Minecraft 通用 API：
import net.minecraft.block.BlockState;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemPlacementContext;
// 这些都在 main sourceSet 范围内，Fabric 不区分
```

### 7.7 动态/静态路径选择

```java
// 若方块需要根据 BlockState 切换贴图/发光/子模型：
public class MyBlock extends CustomBlock
        implements StatefulTextureProvider, DynamicModelDecorator { ... }
//                                         ↑ 必须实现此标记接口！
// 否则所有状态的模型完全相同（使用 defaultState 烘焙）
```

### 7.8 bake 阶段 World = null

```java
// MultiBlockHandler.handle(BlockState, World, BlockPos)
// bake 阶段传入的 World 为 null → 无法在 bake 时查询相邻方块
// 解决：MultiBlock 逻辑必须在渲染时（BakedModel.getQuads()）执行
```

### 7.9 JVM 类字面量不触发初始化（已解决）

```java
// ❌ 旧设计：Renderers.Registry 枚举 + 类字面量 TextBlockRenderer.class
//    问题：JLS §12.4.1 规定 .class 不触发类初始化 → 静态块不执行 → 工厂未注册
// ✅ 当前方案：initRenderers() 直接调用 BlockEntityRendererRegistry.register("text", TextBlockRenderer::new)
```

### 7.10 变体/变种模型标识解析 🆕（2026-12-02 修复要点，2026-12-14 升级）

**陷阱**：blockstate 用 multipart 选择连接变体模型（如 `block/bench02-left`），
或变种方块经由代码构造子模型（如 `block/bus_stop_pole01`、`block/bench03_2`），
但 `ModelPluginRegistry.resolveBlock()` 若只做精确 `block/<方块名>` 匹配，会匹配失败，
导致连接变体/变种模型不应用旋转装饰器（表现为"连接触发了但朝向不转"或"变种样式未被接管"）。

**修复方案**：从右向左逐段剥离最外层分段做回退匹配。
`stripRightmostSegment()` 同时支持 `-` 形状后缀（`-left/-right/-long`）与 `_` 变种名分段
（`_2/_acacia/_01`），取两者中更靠右的分隔符剥除，直到命中已注册方块或无可剥离段：

```java
static Block resolveBlock(Identifier modelId) {
    if (!modelId.getPath().startsWith("block/")) return null;
    String blockPath = modelId.getPath().substring("block/".length());
    while (true) {
        Block block = lookupBlock(modelId.getNamespace(), blockPath);
        if (block != null) return block;
        blockPath = stripRightmostSegment(blockPath);
        if (blockPath == null) return null;
    }
}

// 同时支持 - 形状后缀与 _ 变种名分段的最外层剥离
private static String stripRightmostSegment(String path) {
    int dashIndex = path.lastIndexOf('-');
    int underscoreIndex = path.lastIndexOf('_');
    int separatorIndex = Math.max(dashIndex, underscoreIndex);
    if (separatorIndex <= 0) return null;
    return path.substring(0, separatorIndex);
}

private static Block lookupBlock(String namespace, String blockPath) {
    Identifier id = new Identifier(namespace, blockPath);
    // 必须用 containsId 判断存在性！
    // Registry.get() 对未注册 ID 返回默认条目（方块注册表为 Blocks.AIR）而非 null
    return Registries.BLOCK.containsId(id) ? Registries.BLOCK.get(id) : null;
}
```

**推论**：
- 所有已注册方块 ID 均不含连字符，且基础名不含变种名后续数字段，此回退策略不会误截断真实方块 ID。
  设计新方块 ID 时**不要使用连字符**，变种交集命名也要避免与基础块 ID 混淆。
- 已注册变种（如 `bus_stop_roof02`、`bench03_2`）会被**精确匹配首先命中**，回退仅覆盖
  multipart 形状变体（`-left/-right/-long`）与解析链中可能串过的未注册中间段；
  物品模型包围盒回退则另走 `ItemDisplayScaleProvider.resolveInheritedBaseModelPath()`
  「先剥尾部数字段再剥 `_` 分段」双模式（见 §7.11），两条回退链各自覆盖不同的命名模式。

**配套约定（blockstate left/right 映射）**：对 `LineConnectable` 方块，
`left=true → <base>-right` 模型、`right=true → <base>-left` 模型。
该映射与直觉相反是因为模型几何以 NORTH 朝向的 X 轴正负定义左右扶手，
而 blockstate 的 `left`/`right` 是面向玩家语义，multipart 选择时需交换。
`BusStopPoleBlock` 虽不实现 `LineConnectable`，仍复用同一 `LEFT`/`RIGHT` 属性与映射约定
（空手右键按玩家方位写入，见 §4.4 方块表）。

### 7.11 纹理变种批量注册（同几何·异贴图）🆕（2026-12-14）

**目标**：同几何、仅贴图不同的系列（bench03/04 序号、公交站、告示板01、盲道、电线杆带底座）
批量注册为**独立方块**，且**不复制任何几何 JSON**——以「代码构造子模型 + 父继承」替代。

**三件套分工（服务端注册 / 客户端模型拦截 / 数据生成各司其职，互不耦合）：**

1. **服务端 `TextureVariantRegistry`（静态工具类 + `registerAll()` 范式，仿 `BenchWoodVariant`）**
   - 每个变种注册独立方块 + `BlockItem`，复用对应基础方块类 + 静态纹理覆盖构造函数
     （实现 `StatefulTextureProvider`，用 `TextureOverrideSupport.staticHandler(overrides)`
     一键补全 `#` 前缀并包装为不可变映射）。
   - 每种变种的纹理变量**从基础模型 JSON 逐一确认**（如 bench03=`"0"`、bus_stop_roof=`"1"`、
     电线杆=`"0"`），覆盖映射**单点定义**，方块注册与模型解析两处复用，
     保证「方块看到的贴图」与「模型渲染的贴图」**同源**——改注册即改渲染，不会出现紫黑方块。
   - 命名约定 `{基础名}{分隔符}{变种名}{形状后缀}`：木材/序号等系列用 `_` 分隔，
     公交站系列分隔符为空串（直接与基础名拼接，如 `bus_stop_pole01`、`utility_pole_ground`）。

2. **客户端 `BenchVariantModelResolver`（模型加载拦截）+ `TextureOverrideModelLoader`**
   - `Series` 枚举声明每条系列（基础名、分隔符、变种名清单、形状集、覆盖工厂），
     `buildVariants()` 展开 `Series × 变种 × Shape` 生成「变体模型 ID → 父模型 + 覆盖映射」。
   - 通过 Fabric `ModelResolver` 拦截变体模型 ID，返回代码构造的空 `elements`
     `JsonUnbakedModel`——`parent` 指针继承基础模型几何、自有 `textureMap` 承载覆盖，
     与 vanilla JSON parent 机制完全等价，**几何零重复**。
   - `TextureOverrideModelLoader.modifyModelOnLoad` 把 handler 的 defaultState 覆盖映射写入
     `JsonUnbakedModel.textureMap`（Access Widener 放开字段，替代反射；
     Yarn 字段名反射在 remap 后必失败）。

3. **数据生成 `ItemDisplayScaleProvider`（物品五档 display 统一输出）**
   - 变种物品模型由 CustomBlockModelProvider 基础生成 + 本 provider 补齐 display，
     对代码构造子模型按父基础模型回退：`resolveInheritedBaseModelPath()` **双模式逐层回退**
     （先剥尾部数字段适配 `bus_stop_roof02` 拼接命名，再剥 `_` 分段适配 `bench03_2` 序号命名）。
   - **优雅降级**：父模型也无 `elements` 时回退标准方块基准（16 单位、中心 8,8,8），
     保证每个物品模型都具备完整五档 display，杜绝「仅 parent 无 display」残缺状态。

**常见问题定位顺序**：紫黑方块 → 查覆盖映射是否在 `TextureVariantRegistry` 单点定义且与模型 JSON
纹理变量一致；样式（旋转/偏移）未生效 → 查 `ModelPluginRegistry.resolveBlock()` 是否能从变体模型 ID
回退到已注册变种方块；物品展示尺寸异常/无 display → 查 `ItemDisplayScaleProvider` 双模式回退与
降级基准。

### 7.12 形状变种回退与资源目录陷阱 🆕（2026-12-14）

**现象**：系列变种方块（如 `bus_stop_roof02`、`bus_stop_pole01`、`notice_board_01_1`
线性连接的 `-left`/`-right`）**无碰撞箱 / 无法选中**，基础方块正常。

**根因（两个独立阻断点，需同时满足才正常）**：

1. **服务端形状解析缺文件回退**：变种不落盘独立模型 JSON（客户端由
   `BenchVariantModelResolver` 按「空 elements + parent 继承 + 纹理覆盖」动态构造），
   而 `ShapeResolver` 缺文件时直接返回空形状 → 变种无碰撞/不可选。
   **修复**：`ShapeResolver.parseFallbackParent` 与客户端同款回退——先按
   `SHAPE_SUFFIXES`（`-left`/`-right`/`-long`）剥几何形状后缀，再从长到短截前缀、
   以「首个存在的模型文件」为基础模型递归解析；`modelFileExists` + `knownModelIds`
   （`ConcurrentHashMap.newKeySet()`）缓存命中，避免回退路径重复无效 IO。

2. **生成的 blockstate 进不了运行时 classpath**：`src/main/generated`（`runDatagen` 输出）
   未被 `build.gradle` 显式配置为资源目录，blockstate 在运行时读不到，
   即使形状解析逻辑正确也会取到空几何。
   **修复**：`build.gradle` 中
   `sourceSets.main.resources.srcDirs += 'src/main/generated'`，
   并在日常维护中**保留**该配置（防止后续整理 build.gradle 时随手删掉）。

**新方块接入提醒**：
- 街道设施方块继承 `ModelShapeStreetBlock`（§4.4 表中条目）即自带算形与回退，
  无需手写任何形状代码；系列变种也无需额外形状处理。
- 确认新增方块的基础模型 JSON 存在（回退需要「可命中的基础模型」作为几何来源）。

### 7.13 邻居依赖偏移：状态自计算范式 🆕（2026-12-15）

**背景**：渲染偏移接口 `Offset#getOffset` 只接收 `BlockState`——偏移必须能作为
`BlockState` 的纯函数存在，渲染热路径零世界依赖（BakedModel / BlockEntityRenderer 等
按 BlockState 缓存才能成立）。因此需要"按邻居方块决定"的偏移/碰撞（如消防栓护柱
在下方为消防类型方块时整块下沉一格嵌入底座），**禁止**在渲染 / 算形期查询世界。

**正确做法（状态自计算，参考 `FireHydrantBollardBlock`）**：
- 新增布尔状态属性（如 `SUNK`）并在 `appendProperties` 注册。
- 在<b>放置</b>（`getPlacementState`）与<b>下方邻居变化</b>
  （`getStateForNeighborUpdate`）阶段，用消防栓族基类内聚的静态方法
  （`FireHydrantBlock.isFireHydrantBelow`）判定并写入自身状态。
- `getOffset(BlockState)` 按状态返回预构建常量（零分配：下沉 `{0, -1, 0}` /
  `Offset.ZERO_OFFSET`，禁止 new）；`getCollisionShape` 下沉态返回
  `VoxelShapes.empty()` 共享常量。
- 渲染期仅按状态读取 → 完全兼容「按 BlockState 缓存」（`ModelShapeStreetBlock`
  全局 `OUTLINE/COLLISION_SHAPE_CACHE` 等），无需绕过任何缓存。

> **判定归属约定**：需要"按下方的方块类型判定"的类别判断，统一收敛到消防栓族基类内聚的静态方法
> （如 `FireHydrantBlock.isFireHydrantBelow`），判定基于 `instanceof FireHydrantBlock`（覆盖基类与全部子类），不要在别的方块类里散落 `instanceof` 具体子类判断。

---

## 8. 编译命令

```powershell
# 设置 JDK 21 并构建
$env:JAVA_HOME="E:\Java-jdk\21"
./gradlew build -x test

# 完整构建含测试
./gradlew build
```

---

## 9. 关键文件速查

| 文件 | 作用 |
|------|------|
| `build.gradle` | Loom 17-SNAPSHOT + splitEnvironmentSourceSets + `fabricApi.configureDataGeneration`；`sourceSets.main.resources.srcDirs` 显式纳入 `src/main/generated`（保证生成的 blockstate 进入运行时 classpath） |
| `src/main/.../CustomBlock.java` | 统一分派中枢：placement + interaction |
| `src/main/.../properties/model/` | 所有模型能力接口（Rotatable、Directional、Axial、Connectable、LineConnectable、Offset、SubModelProvider、SignTextProvider...） |
| `src/main/.../properties/shape/` | 形状能力接口（`ShapeProvider` 语义形状 + `ofPreset`/`ofModel` 静态工厂、`ShapeDetail` 碰撞/选择 LOD 档位配置） |
| `src/main/.../util/shape/` | 形状数据层：`PixelBox`（像素轴对齐盒）、`BlockShape`（不可变盒集容器 + rotateX/Y/Z/translate 链式变换 + VoxelShape 缓存）、`ShapePreset`（11 个语义预设）、`ShapeLod`（FULL/SIMPLE/BASE 三档）、`ShapeResolver`（从 blockstate/模型 JSON 自动解析几何，按状态缓存） |
| `src/main/.../properties/GuiInteractive.java` | GUI 交互接口（`multi_line`/`single_line`/`simple` 三种 GUI 类型常量） |
| `src/main/.../block/AbstractConnectingBlock.java` | 四方向连接实现地基类（`ConnectingBlock` + `Connectable`） |
| `src/main/.../block/AbstractLineConnectingBlock.java` | 轴向连接实现地基类（`LineConnectingBlock` + `LineConnectable`） |
| `src/main/.../block/ConnectingBlock.java` / `LineConnectingBlock.java` | 连接型方块纯标示类（`instanceof` 判断用） |
| `src/main/.../block/street/` | 街道设施方块（`StreetBlock` 基类 + 长椅/公交站/井盖/盲道等） |
| `src/main/.../block/street/ModelShapeStreetBlock.java` | 街道设施「模型自动算形」统一接线基类：继承 `StreetBlock` + `ShapeProvider`/`ShapeDetail`，内置 `MODEL_SHAPE = ofModel()`、全局 `OUTLINE/COLLISION_SHAPE_CACHE` 与 `toFacingShape`（rotateY → translate），9 个街道方块继承即一键算形 |
| `src/main/.../block/street/TextureVariantRegistry.java` | 变种批量注册工具类：14 个独立变种方块 + BlockItem、纹理变量常量与覆盖映射单点定义（`registerAll()` + `*Overrides()` 工厂） |
| `src/client/.../model/BenchVariantModelResolver.java` | 变体模型解析器：`Series`/`Shape` 枚举展开，代码构造空 `elements` 父继承子模型 |
| `src/client/.../model/TextureOverrideModelLoader.java` | 贴图覆盖静态消费端：`modifyModelOnLoad` 将覆盖写入 `JsonUnbakedModel.textureMap`（Access Widener） |
| `src/main/.../block/entity/` | 方块实体（`ChineseCoreBuildingEntities`、`CustomBlockEntity`、`TextBlockEntity`、`TextLine`） |
| `src/main/.../network/` | 文字数据网络层（`TextBlockService`、`TextBlockPayload`） |
| `src/main/.../util/PlacementBehavior.java` | 放置挂钩接口（util 包，非渲染能力） |
| `src/main/.../util/BlockUtil.java` | 方块工具类（像素 ↔ 方块单位转换） |
| `src/main/.../util/BakedModelSpec.java` | 烘焙数据容器 + 5 个延迟求值 handler 字段 |
| `src/main/.../util/BakeContext.java` | 烘焙上下文（block + state + spec） |
| `src/main/.../util/AnchorPoint.java` | 锚点 record（name + position + rotation + scale） |
| `src/main/.../util/handler/` | 6 个函数式处理器接口 |
| `src/client/.../model/ModelPluginRegistry.java` | 两阶段注册入口（DECORATOR → TRANSFORMER） |
| `src/client/.../model/ModelBakePluginRegistry.java` | 5-PLUGIN 烘焙链（按优先级排序） |
| `src/client/.../model/plugin/` | 5 个 BakePlugin 实现 |
| `src/client/.../model/postProcessing/` | 4 个 BakedModel 包装器 + DecoratorBakedModel 基类 |
| `src/client/.../renderer/pipeline/api/` | 装饰器接口（UnifiedRenderDecorator / BakedModelDecorator / BlockEntityDecorator） |
| `src/client/.../renderer/pipeline/context/` | 渲染上下文（BakedModelContext / BlockEntityRendererContext） |
| `src/client/.../renderer/pipeline/decorator/` | 装饰器实现（Offset/Rotation/Text/SubModel + SubModelRendererBase） |
| `src/client/.../renderer/pipeline/UnifiedRenderPipelineRegistry.java` | 装饰器注册与链式组装 |
| `src/client/.../renderer/Renderers.java` | 渲染器注册入口（`initRenderers()` 注册 TextBlockRenderer） |
| `src/client/.../renderer/BlockEntityRendererRegistry.java` | 方块实体渲染器注册中心（`register("text", TextBlockRenderer::new)`） |
| `src/client/.../renderer/TextBlockRenderer.java` | 文字层方块实体渲染器（BER 管线，装饰器链 Offset→Rotation→Text） |
| `src/client/.../gui/GuiScreenRegistry.java` | GUI 屏幕工厂注册表（`multi_line`/`single_line`/`simple`） |
| `src/client/.../gui/` | 文字编辑屏幕（`AbstractTextScreen`、`TextBlockScreen`、`SingleLineScreen`、`SimpleTextScreen` 等） |
| `src/client/.../datagen/ChineseCoreBuildingDataGenerator.java` | 数据生成入口（fabric-datagen entrypoint） |
| `src/client/.../datagen/CustomBlockModelProvider.java` | 基础模型生成器（自动扫描 CustomBlock 生成 blockstate，跳过已手写资源） |
| `src/client/.../datagen/ItemDisplayScaleProvider.java` | 普通方块物品模型统一展示生成器（按官方 block/block.json 五档基准自适应生成 gui/ground/fixed/thirdperson/firstperson display；`ModelBounds` 统计最大跨度+几何中心，统一缩放 `min(1, 16/跨度)`，`computeCenterFix` 中心修正消除超界模型错位） |
| `src/client/.../datagen/RoadSignsBlockDataProvider.java` | 路标特化生成器（追加 gui_light 和 display 配置） |
| `src/client/.../ChineseCoreBuildingClient.java` | 客户端 6 步注册流程 |
| `apiWiki.md` | 完整 API 文档 + 接口层次图 + 使用示例 |
| `HANDOVER_PROMPT.md` | 本文档——项目交接提示词 |
| `RENDERING_PIPELINE_PROPOSAL.md` | 渲染管线技术方案与实施报告（含差异对照、阻塞点、路线图） |
| `CODE_PHILOSOPHY.md` | 代码编写规范（20 条实施指南） |