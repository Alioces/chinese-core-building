# Chinese Core Building

> 面向中式建筑主题的装饰性方块模组（Minecraft 1.20.1 + Fabric Loader 0.16+）

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 项目索引与快速入门 |
| **编写时间** | 2026-10-29 |
| **最近修订** | 2026-12-15 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核，与当前代码同步；核心接口表已同步 `BusStopPoleBlock` 空手右键交互与形状接入说明；`SignTextProvider` 行已同步 `BusStopSignBlock` 默认文字行播种位置（z 限定 0.3，x/y 不做限定） |

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.13 | 2026-12-15 | Alioces | `BusStopSignBlock` 默认文字行位置调整：`DEFAULT_TEXT_Z` 由 1.01 改为 0.3（z 限定，贴合站牌板面），x/y 不做限定（沿 0.5/0.7 基准按 `LINE_SPACING` 逐行叠放）；位置经 `getDefaultLinePosition` 三端同源（方块播种 / GUI 新增行 / GUI 补空行）；文档索引同步 |
| v1.12 | 2026-12-15 | Alioces | `BusStopPoleBlock` 停止自动邻居连接改为空手右键交互：继承 `StreetBlock`、实现 `Interactive`（`getInteraction()` 按玩家相对方块的水平方位写入 `LEFT`/`RIGHT`，同侧再击收回，手持物品返回 `PASS`），模型变体由 blockstate multipart 切换；`LineConnectable` 行注明公交站柱改为交互伸出（仅复用 `LEFT`/`RIGHT` 属性与 blockstate 映射）；形状系统行更新独立接线案例为继承 StreetBlock 后手动接入 |
| v1.0 | 2026-10-29 | Alioces | 初始编写 |
| v1.1 | 2026-12-02 | Alioces | 补全连接能力接口、烘焙链能力接口清单；编译命令同步为 JDK 21 |
| v1.2 | 2026-12-03 | Alioces | 长椅系列：bench01 端头贴图约定（左右镜像共用端头贴图）；26 个木材变种物品模型统一走数据生成；编译说明同步为 JDK 21+ |
| v1.3 | 2026-12-04 | Alioces | 街道设施性能优化：`Offset.getOffset` 改为零分配常量/查找表（默认 `ZERO_OFFSET`），街区方块 `getOffset` 预构建按朝向查找表；`StreetBlock` 新增朝向形状缓存、`EmergencyTelephoneBoothBlock` 新增 outline/collision 形状缓存，消除掉刻；文档索引同步 |
| v1.4 | 2026-12-08 | Alioces | 文字渲染热路径优化（像素级不变）：`TextBlockRenderer` 装饰器链按 BlockState 缓存（`chainCache` computeIfAbsent，消除每帧链重建与重复 getLines）；`TextDecorator` 套字体 / 发光排版结果 LRU 缓存（各 128 条，消除每帧每行 `Text.copy()` 与 `wrapLines`）；旋转四元数静态常量 `FACE_OUTSIDE_ROTATION`；文档索引同步 |
| v1.5 | 2026-12-13 | Alioces | 普通方块物品模型五档统一展示：`ItemDisplayScaleProvider` 按官方 block/block.json 五档基准自适应生成 display（gui/ground/fixed/thirdperson/firstperson），统一缩放 `min(1, 16/最大跨度)` 解决大模型遮挡视野，`computeCenterFix` 中心修正消除超界模型错位；文档索引同步 |
| v1.6 | 2026-12-14 | Alioces | 新增「纹理变种批量注册（同几何·异贴图）」索引节：`TextureVariantRegistry` 批量注册独立变种方块、`BenchVariantModelResolver` 代码构造父继承子模型、`TextureOverrideModelLoader` 写入 textureMap、`resolveBlock` 双分隔符回退、`ItemDisplayScaleProvider` 双模式父模型回退与优雅降级，链接 apiWiki §4.5；文档索引同步 |
| v1.7 | 2026-12-14 | Alioces | 新增「碰撞箱 / 选择箱（形状系统）」索引节：`ShapeProvider`/`ShapeDetail` 能力接口与 `ShapePreset`/`ShapeLod`/`ShapeResolver`/`BlockShape`/`PixelBox` 数据层说明、按状态缓存约定，以电话亭（ofModel + FULL 档位）与监控摄像头（HEAD 预设）为案例，链接 apiWiki §3.13；文档索引同步 |
| v1.8 | 2026-12-14 | Alioces | 形状系统索引节补充：街道设施统一接线基类 `ModelShapeStreetBlock`（继承 StreetBlock + ofModel + 全局状态缓存 + rotateY→translate，9 个街道方块一键算形）、`ShapeResolver` 变种模型回退（`parseFallbackParent`，与客户端父继承回退语义一致，修复系列变种无碰撞/不可选）、`src/main/generated` 经 build.gradle 纳入 main 资源目录（blockstate 进运行时 classpath）；编译说明补 runDatagen 配套约定；文档索引同步 |
| v1.9 | 2026-12-15 | Alioces | 消防设施类别与护柱状态自计算下沉：`Offset` 明确「偏移只由方块状态决定」约束（不新增接口方法，热路径零世界依赖）；新增 `FireHydrantType` 消防类别标识接口（Marker + 静态 `isFireHydrantBelow`）；`SiameseConnectionBlock` 改继承 `FireHydrantBlock` 归入消防类别；`FireHydrantBollardBlock` 新增下沉属性 `SUNK`，在放置 / 下方邻居更新阶段自计算写入，`getOffset(BlockState)` 按状态返回整块下沉偏移（dy=-1）、`getCollisionShape` 下沉态返回 `VoxelShapes.empty()`（顶部不保留碰撞箱）；文档索引同步 |
| v1.11 | 2026-12-15 | Alioces | `Monitor01Block` 新增右键交互：实现 `Interactive` 接口（`getInteraction()` 右键循环切换头朝向，`Monitor01Head.next()` 枚举递进 center→front→left→right→center，状态仅在服务端写入、模型变体由 blockstate multipart 切换）；核心接口表补充 `Interactive` 服务端交互行；形状系统 Monitor01 案例说明同步 |
| v1.10 | 2026-12-15 | Alioces | 消防栓族判定收敛到方块类：按 YAGNI 反对过度架构原则删除接口 `FireHydrantType`，`isFireHydrantBelow` 静态方法移入消防栓基类 `FireHydrantBlock`、判定逻辑改为 `instanceof FireHydrantBlock`（基类与三通连接器等子类自动命中）；`FireHydrantBollardBlock` 改为调用 `FireHydrantBlock.isFireHydrantBelow`；文档索引同步 |

---

## 设计理念

**方块只声明能力（通过接口），客户端统一扫描接口并自动注册。**
新增方块类型不改任何客户端代码。

## 核心接口（能力声明）

### 渲染 / 放置阶段接口

| 接口 | 能力 | 消费方 |
|------|------|--------|
| `Rotatable` | 16 档任意角度旋转（22.5°/档） | `RotationBakedModel` |
| `Directional` | 4 方向水平朝向（90°/档） | `RotationBakedModel` |
| `Axial` | 旋转轴线约束（X/Y/Z，仅绕指定轴旋转） | `Rotatable.getRotationState()` |
| `Offset` | 3D 空间偏移（零分配：预构建按朝向查找表 / 共享 `ZERO_OFFSET`） | `OffsetBakedModel` + `OffsetDecorator` |
| `Layered` | 渲染层声明（CUTOUT/TRANSLUCENT） | `BlockRenderLayerMap` |
| `SignTextProvider` | 文字层渲染能力 | `TextBakedModel` + `TextBlockRenderer` |
| `GuiInteractive` | 客户端 GUI 交互 | `GuiScreenRegistry` + `UseBlockCallback` |
| `Interactive` | 服务端右键交互（`getInteraction()` 处理器 + `blocksDefaultInteraction` 默认行为阻断） | `CustomBlock.onUse` 自动委托（如 `Monitor01Block` 右键循环切换头朝向、`BusStopPoleBlock` 空手右键伸出左右支架） |
| `PlacementBehavior` | 放置后处理挂钩 | `CustomBlock.getPlacementState()` |

### 消防族判定（基类静态方法）

| 载体 | 能力 | 消费方 |
|------|------|--------|
| `FireHydrantBlock#isFireHydrantBelow` | 消防栓族基类静态判定（`instanceof FireHydrantBlock`，覆盖消防栓 / 三通连接器等子类） | 玩法逻辑按族识别（消防栓护柱下沉偏移 / 未来水压联动等） |

### 动态连接能力接口

| 接口 | 能力 | 消费方 |
|------|------|--------|
| `LineConnectable` | 轴向（左右）动态连接（长椅等；公交站柱已改 `Interactive` 空手右键伸出，仅复用 `LEFT`/`RIGHT` 属性与 blockstate 映射） | `AbstractLineConnectingBlock` + blockstate multipart 变体模型 |
| `Connectable` | 四方向栅栏式动态连接 | `AbstractConnectingBlock` + blockstate multipart 变体模型 |

### 模型烘焙链能力接口（Block BakedModel 附加数据）

| 接口 | 能力 | 消费方（Plugin） |
|------|------|------------------|
| `StatefulTextureProvider` | 状态驱动贴图覆盖 | `DynamicTexturePlugin`（-900） |
| `SubModelProvider` | 子模型组合 | `SubModelComposerPlugin`（-1000） |
| `LightEmissive` | 状态驱动发光等级 | `EmissivePlugin`（-400） |
| `AnimatableModel` | 逐帧动画变换 | `AnimationControllerPlugin`（-500） |
| `MultiBlockCoordinator` | 多方块组合数据 | `MultiBlockCoordinatorPlugin`（100） |
| `DynamicModelDecorator` | 延迟求值标记（渲染期按实际 BlockState 重算） | `ModelPluginRegistry` 分流 |

> ⚠️ 说明：烘焙链中贴图/发光 handler 当前已存入 `BakedModelSpec` 但缺少渲染消费端
> （`DynamicTextureBakedModel` / `EmissiveBakedModel`），动态贴图与动态发光功能暂不可用，
> 详见 [RENDERING_PIPELINE_PROPOSAL.md §3.2](RENDERING_PIPELINE_PROPOSAL.md)。

## 项目结构

```
src/
├── main/java/          ← 服务端：Block、BlockEntity、接口、工具类
└── client/java/        ← 客户端：模型管线、装饰器、渲染器、GUI、数据生成
```

## 文档

| 文档 | 内容 |
|------|------|
| [apiWiki.md](apiWiki.md) | 完整 API 文档 + 接口层次图 + 使用示例 |
| [HANDOVER_PROMPT.md](HANDOVER_PROMPT.md) | 项目交接提示词（设计方向、常见陷阱） |
| [RENDERING_PIPELINE_PROPOSAL.md](RENDERING_PIPELINE_PROPOSAL.md) | 渲染管线技术方案与实施报告 |
| [CODE_PHILOSOPHY.md](CODE_PHILOSOPHY.md) | 代码编写规范（20 条实施指南） |

## 纹理变种批量注册（同几何·异贴图）

同几何、仅贴图不同的系列批量注册为**独立方块**，且不复制任何几何 JSON——
以「代码构造子模型 + 父继承」替代。全链路分服务端注册、客户端模型拦截、数据生成三步，
详见 [apiWiki.md §4.5](apiWiki.md#45-变种批量注册与代码构造子模型纹理变种)：

| 环节 | 类 / 方法 | 职责 |
|------|-----------|------|
| 服务端注册 | `TextureVariantRegistry.registerAll()` | 批量注册 14 个独立变种方块 + BlockItem（bench03/04 序号、公交站×5、告示板01×2、盲道×2、`utility_pole_ground`），复用基础方块类 + 静态纹理覆盖构造函数 |
| 纹理覆盖映射 | `TextureVariantRegistry.*Overrides()` | 纹理变量常量与基础模型 JSON 一一对应，覆盖映射单点定义供注册与模型解析同源复用，杜绝紫黑方块 |
| 客户端拦截 | `BenchVariantModelResolver` | `Series × 变种 × Shape` 枚举展开，返回空 `elements` 父继承子模型（parent 继承几何、自有 textureMap 承载覆盖） |
| 静态消费端 | `TextureOverrideModelLoader` | `modifyModelOnLoad` 把覆盖写入 `JsonUnbakedModel.textureMap`（Access Widener 替代反射） |
| 方块回退 | `ModelPluginRegistry.resolveBlock()` | `stripRightmostSegment()` 双分隔符（`-`/`_`）逐段回退，样式装饰器全命中 |
| 物品 display | `ItemDisplayScaleProvider` | 双模式父模型回退（先剥尾部数字段、再剥 `_` 分段）+ 标准方块基准优雅降级 |

## 碰撞箱 / 选择箱（形状系统）

一套与渲染管线解耦的独立取形体系：**谁需要谁实现，谁实现谁接线**——
形状几何完全由方块自身在 `getCollisionShape` / `getOutlineShape` 中接线，
不参与自动分派。详见 [apiWiki.md §3.13](apiWiki.md#313-形状系统碰撞箱-选择箱)：

| 能力 / 工具 | 说明 | 案例 |
|------|------|------|
| `ShapeProvider`（能力接口） | 提供当前状态默认姿态几何（`getShape` 返回 `BlockShape`）；静态工厂 `ofPreset`（包装预设）/ `ofModel`（模型自动解析） | 电话亭 `ShapeProvider.ofModel()` |
| `ShapeDetail`（能力接口） | 独立声明碰撞 / 选择腔 LOD 档位（默认碰撞 SIMPLE、选择 FULL） | 电话亭 `getCollisionLod()` 覆写为 `FULL` |
| `ModelShapeStreetBlock`（统一接线基类） | 继承 `StreetBlock` + `ShapeProvider`/`ShapeDetail`：内置 `MODEL_SHAPE = ofModel()`、全局 `OUTLINE/COLLISION_SHAPE_CACHE` 与 `toFacingShape`（先 `rotateY` 再按 `getOffset` 平移，与渲染期 Rotation→Offset 顺序一致）；继承即一键算形 | 9 个街道方块（配电箱3、马路牙子、缴费二维码牌、路灯杆、公交站牌、告示板系列、顶棚、顶棚支架、侧栏公告牌）；同范式独立接线可参考 `BusStopPoleBlock`（继承 `StreetBlock` 后手动实现 `ShapeProvider`/`ShapeDetail`） |
| `ShapePreset`（数据层） | 11 个语义预设（`AIR`/`FULL_BLOCK`/`SLAB_BOTTOM`/`SLAB_TOP`/`TRAPDOOR_*`/`HEAD`/`WALL`/`FENCE`/`POST` 等），缓存不可变 `BlockShape` | 监控摄像头 `ShapePreset.HEAD.toVoxelShape()`（`Monitor01Block` 另实现 `Interactive`，右键经 `getInteraction()` 按 `Monitor01Head.next()` 循环切换头朝向，详见 apiWiki §3.13.4） |
| `ShapeLod`（数据层） | 三档精度：`FULL` 全频段 / `SIMPLE` 连通合并（≤4 盒）/ `BASE` 整体外接盒 | 碰撞箱默认 SIMPLE、中空结构用 FULL |
| `ShapeResolver`（数据层） | 从 blockstate/模型 JSON 自动解析几何，按状态缓存（`ofModel()` 底层委托）；**缺模型文件时 `parseFallbackParent` 变种回退**（剥形状后缀 + 逐段前缀命中基础模型，与客户端父继承回退语义一致，修复系列变种无碰撞/不可选） | 电话亭模型自动取形；公交站/告示板系列变种兜底 |
| `BlockShape` / `PixelBox`（数据层） | 不可变盒集容器 + `rotateX/Y/Z`/`translate` 链式变换 + 预构建 `VoxelShape` 缓存；像素坐标系轴对齐盒 | 电话亭 `rotateY().translate().toVoxelShape()` |
| 按状态缓存约定 | `ShapeResolver` 首查缓存；继承 `ModelShapeStreetBlock` 已内置全局状态缓存（`BlockState` 含方块引用、跨方块安全），其余方块建议按 BlockState 缓存最终结果 | `StreetBlock.FACING_SHAPE_CACHE`、电话亭 `OUTLINE/COLLISION_SHAPE_CACHE`、`ModelShapeStreetBlock` 全局缓存 |

## 编译

```powershell
$env:JAVA_HOME="E:\Java-jdk\21"
./gradlew build -x test
```

> Loom 1.17-SNAPSHOT 需要 **JDK 21+** 运行 Gradle（本机系统默认 Java 17 不满足，
> 实测使用 IntelliJ JBR 25 运行 Gradle/datagen 成功），但编译目标为 Java 17。
>
> 数据生成：`./gradlew runDatagen` 输出至 `src/main/generated`，该目录必须由
> `build.gradle` 的 `sourceSets.main.resources.srcDirs` 显式纳入 main 资源集，
> 否则生成的 blockstate 进不了运行时 classpath，会导致系列变种方块无碰撞箱 / 无法选中
> （详见 [HANDOVER_PROMPT.md §7.12](HANDOVER_PROMPT.md#712-形状变种回退与资源目录陷阱-2026-12-14)）。