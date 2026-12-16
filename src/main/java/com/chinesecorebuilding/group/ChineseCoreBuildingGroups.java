package com.chinesecorebuilding.group;

import com.chinesecorebuilding.block.ChineseCoreBuildingBlocks;
import com.chinesecorebuilding.block.street.BenchWoodVariant;
import com.chinesecorebuilding.block.street.StreetGuardrailBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import static com.chinesecorebuilding.ChineseCoreBuildingMod.*;

/**
 * 创造模式物品组注册中心。
 * <p>
 * 负责注册本模组的所有创造模式物品组（ItemGroup），
 * 物品组显示在创造模式物品栏中，包含本模组的所有物品。
 * </p>
 * <p>
 * 初始化时机：由 {@link com.chinesecorebuilding.ChineseCoreBuildingMod#onInitialize()} 调用 {@link #initialize()}。
 * </p>
 */
public class ChineseCoreBuildingGroups {

    /**
     * 路标物品组。
     * <p>
     * 在创造模式物品栏中显示为一个独立标签页，包含所有路标类方块。
     * </p>
     * <ul>
     *     <li>图标：堤坝路标方块 ({@link ChineseCoreBuildingBlocks#embankment_road01})</li>
     *     <li>显示名称：翻译键 {@code itemGroup.chinese-core-building.group.road}</li>
     *     <li>内容：所有注册的路标方块物品（警告标志 + 禁令标志）</li>
     * </ul>
     */
    public static final ItemGroup ROAD_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            id("road_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ChineseCoreBuildingBlocks.embankment_road01))
                    .displayName(Text.translatable(MOD_GROUP + "road"))
                    .entries((context, entries) -> {
                        entries.add(ChineseCoreBuildingBlocks.beware_of_crosswind.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossbuck_symbol.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads04.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads05.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads06.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads07.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads08.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads09.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads10.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossroads11.asItem());
                        entries.add(ChineseCoreBuildingBlocks.embankment_road01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.embankment_road02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.falling_rocks_on_left.asItem());
                        entries.add(ChineseCoreBuildingBlocks.falling_rocks_on_right.asItem());
                        entries.add(ChineseCoreBuildingBlocks.hump_back_bridge.asItem());
                        entries.add(ChineseCoreBuildingBlocks.keep_distance.asItem());
                        entries.add(ChineseCoreBuildingBlocks.lane_induce01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.lane_induce02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.lane_induce03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.lane_induce04.asItem());
                        entries.add(ChineseCoreBuildingBlocks.lane_induce05.asItem());
                        entries.add(ChineseCoreBuildingBlocks.obstacle_bypass_left.asItem());
                        entries.add(ChineseCoreBuildingBlocks.obstacle_bypass_right.asItem());
                        entries.add(ChineseCoreBuildingBlocks.obstacle_bypass_both_sides.asItem());
                        entries.add(ChineseCoreBuildingBlocks.reversible_ahead.asItem());
                        entries.add(ChineseCoreBuildingBlocks.road_narrows_on_both_sides.asItem());
                        entries.add(ChineseCoreBuildingBlocks.road_narrows_on_left.asItem());
                        entries.add(ChineseCoreBuildingBlocks.road_narrows_on_right.asItem());
                        entries.add(ChineseCoreBuildingBlocks.road_work01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.road_work02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.rough_road_ahead.asItem());
                        entries.add(ChineseCoreBuildingBlocks.speed_hump_ahead.asItem());
                        entries.add(ChineseCoreBuildingBlocks.stripe_symbol01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.stripe_symbol02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.stripe_symbol03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_accident_ahead.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_lights_ahead.asItem());
                        entries.add(ChineseCoreBuildingBlocks.tunnel.asItem());
                        entries.add(ChineseCoreBuildingBlocks.two_way_traffic.asItem());
                        entries.add(ChineseCoreBuildingBlocks.videl_to_people_with_disabilities01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.videl_to_people_with_disabilities02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.village.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_children01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_children02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_livestock.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_non_motor_vehicles.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_pedestrians01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_pedestrians02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.watch_for_wild_animals.asItem());

                        entries.add(ChineseCoreBuildingBlocks.axle_weight_limit.asItem());
                        entries.add(ChineseCoreBuildingBlocks.do_not_enter.asItem());
                        entries.add(ChineseCoreBuildingBlocks.end_of_km_h.asItem());
                        entries.add(ChineseCoreBuildingBlocks.end_of_no_overtaking.asItem());
                        entries.add(ChineseCoreBuildingBlocks.give_way_to_oncoming_vehicles.asItem());
                        entries.add(ChineseCoreBuildingBlocks.height_limit.asItem());
                        entries.add(ChineseCoreBuildingBlocks.km_h_and_no_entry.asItem());
                        entries.add(ChineseCoreBuildingBlocks.motor_vehicles_only.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_honking.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_large_buses.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_mini_buses.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_motor_vehicles.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_overtaking.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_parking.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_pedestrians.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_stoping.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_straight_thru_or_right_turn.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_straight_thru_or_left_turn.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_trailers_or_semi_teailers.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_trucks.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_turn_left.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_turn_right.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_turn_straight.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_turns.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_u_turn.asItem());
                        entries.add(ChineseCoreBuildingBlocks.stop.asItem());
                        entries.add(ChineseCoreBuildingBlocks.stop_for_inspection.asItem());
                        entries.add(ChineseCoreBuildingBlocks.this_area.asItem());
                        entries.add(ChineseCoreBuildingBlocks.weight_limit.asItem());
                        entries.add(ChineseCoreBuildingBlocks.width_limit.asItem());
                        entries.add(ChineseCoreBuildingBlocks.yield.asItem());
                    })
                    .build()
    );

    /**
     * 道路设施物品组。
     * <p>
     * 在创造模式物品栏中显示为一个独立标签页，包含所有街道常见设施方块。
     * </p>
     * <ul>
     *     <li>图标：马路牙子方块 ({@link ChineseCoreBuildingBlocks#curb})</li>
     *     <li>显示名称：翻译键 {@code itemGroup.chinese-core-building.group.street}</li>
     *     <li>内容：植草砖、井盖、盲道、马路牙子、门牌号、公交站设施</li>
     * </ul>
     */
    public static final ItemGroup STREET_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            id("street_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ChineseCoreBuildingBlocks.curb))
                    .displayName(Text.translatable(MOD_GROUP + "street"))
                    .entries((context, entries) -> {
                        entries.add(ChineseCoreBuildingBlocks.grass_paver01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.manhole_cover01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.manhole_cover02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.manhole_cover03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.tactile_paving_tile01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.tactile_paving_tile02.asItem());
                        entries.add(Registries.BLOCK.get(id("tactile_paving_tile01_yellow")).asItem());
                        entries.add(Registries.BLOCK.get(id("tactile_paving_tile02_2")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.curb.asItem());
                        entries.add(ChineseCoreBuildingBlocks.door_plate.asItem());
                        entries.add(ChineseCoreBuildingBlocks.bus_stop_sign.asItem());
                        entries.add(ChineseCoreBuildingBlocks.bus_stop_notice_board.asItem());
                        entries.add(Registries.BLOCK.get(id("bus_stop_notice_board02")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.bus_stop_roof.asItem());
                        entries.add(Registries.BLOCK.get(id("bus_stop_roof02")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.bus_stop_roof_bracket.asItem());
                        entries.add(Registries.BLOCK.get(id("bus_stop_roof_bracket02")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.bus_stop_pole.asItem());
                        entries.add(Registries.BLOCK.get(id("bus_stop_pole01")).asItem());
                        entries.add(Registries.BLOCK.get(id("bus_stop_pole02")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.monitor01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.warninglight.asItem());
                        entries.add(ChineseCoreBuildingBlocks.utility_pole.asItem());
                        entries.add(Registries.BLOCK.get(id("utility_pole_ground")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossarm01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.crossarm02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.electrical_box01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.electrical_box02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.electrical_box03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.emergency_telephone_booth.asItem());
                        entries.add(ChineseCoreBuildingBlocks.fire_hydrant01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.fire_hydrant_bollard.asItem());
                        entries.add(ChineseCoreBuildingBlocks.siamese_connection.asItem());
                        entries.add(ChineseCoreBuildingBlocks.green_belt_guardrail01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.no_parking_signs.asItem());
                        entries.add(ChineseCoreBuildingBlocks.notice_board_01.asItem());
                        entries.add(Registries.BLOCK.get(id("notice_board_01_1")).asItem());
                        entries.add(Registries.BLOCK.get(id("notice_board_01_2")).asItem());
                        entries.add(ChineseCoreBuildingBlocks.parking_fee_qr_code.asItem());
                        entries.add(ChineseCoreBuildingBlocks.street_lamp.asItem());
                        entries.add(ChineseCoreBuildingBlocks.street_lamp_pole01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.solar_panel01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_light01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_light02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_light04.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_pole.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_pole_base01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_pole_horizontal01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.traffic_pole_horizontal02.asItem());

                        // 街道护栏批次（Register-Resource 导入）：护栏类
                        entries.add(StreetGuardrailBlocks.cavalry.asItem());
                        entries.add(StreetGuardrailBlocks.cavalry_yellow.asItem());
                        entries.add(StreetGuardrailBlocks.city_guardrail01.asItem());
                        entries.add(StreetGuardrailBlocks.city_guardrail02.asItem());
                        entries.add(StreetGuardrailBlocks.city_guardrail02_white.asItem());
                        entries.add(StreetGuardrailBlocks.city_guardrail03.asItem());
                        entries.add(StreetGuardrailBlocks.city_guardrail03_cinerous.asItem());
                        entries.add(StreetGuardrailBlocks.construction_fence.asItem());
                        entries.add(StreetGuardrailBlocks.knife_rest.asItem());
                        // 街道护栏批次：路障类
                        entries.add(StreetGuardrailBlocks.barricade01.asItem());
                        entries.add(StreetGuardrailBlocks.barricade02.asItem());
                        entries.add(StreetGuardrailBlocks.barricade03.asItem());
                        entries.add(StreetGuardrailBlocks.crash_barrel.asItem());
                        entries.add(StreetGuardrailBlocks.steel_pipe_car_stopper.asItem());
                        entries.add(StreetGuardrailBlocks.steel_pipe_car_stopper_yellow.asItem());
                        // 街道护栏批次：隔离设施类
                        entries.add(StreetGuardrailBlocks.crossing_piles.asItem());
                        entries.add(StreetGuardrailBlocks.water_safety_barriers.asItem());
                        entries.add(StreetGuardrailBlocks.water_safety_barriers_yellow.asItem());
                        // 街道护栏批次：升降柱类（多状态交互）
                        entries.add(StreetGuardrailBlocks.bollard.asItem());
                        // 街道护栏批次：其他街道设施
                        entries.add(StreetGuardrailBlocks.stone_stump.asItem());
                        entries.add(StreetGuardrailBlocks.stone_stump_02.asItem());
                        entries.add(StreetGuardrailBlocks.signboard.asItem());
                        entries.add(StreetGuardrailBlocks.signboard_yellow.asItem());
                        entries.add(StreetGuardrailBlocks.speed_bumps.asItem());
                        entries.add(StreetGuardrailBlocks.parking_check.asItem());
                    })
                    .build()
    );

    /**
     * 桌椅物品组。
     * <p>
     * 在创造模式物品栏中显示为一个独立标签页，包含所有长椅方块。
     * </p>
     * <ul>
     *     <li>图标：长椅01 方块（{@link ChineseCoreBuildingBlocks#bench01}）</li>
     *     <li>显示名称：翻译键 {@code itemGroup.chinese-core-building.group.bench}</li>
     * <li>内容：原版 bench01~04 + bench01/bench02 的 26 个木材变种
     *     （13 种木材 × 主/次纹理槽位两个独立变种，共 60 个方块）</li>
     * </ul>
     */
    public static final ItemGroup BENCH_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            id("bench_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ChineseCoreBuildingBlocks.bench01))
                    .displayName(Text.translatable(MOD_GROUP + "bench"))
                    .entries((context, entries) -> {
                        entries.add(ChineseCoreBuildingBlocks.bench01.asItem());
                        entries.add(ChineseCoreBuildingBlocks.bench02.asItem());
                        entries.add(ChineseCoreBuildingBlocks.bench03.asItem());
                        entries.add(ChineseCoreBuildingBlocks.bench04.asItem());
                        entries.add(Registries.BLOCK.get(id("bench03_2")).asItem());
                        entries.add(Registries.BLOCK.get(id("bench03_3")).asItem());
                        entries.add(Registries.BLOCK.get(id("bench04_2")).asItem());
                        entries.add(Registries.BLOCK.get(id("bench04_3")).asItem());

                        for (String variant : BenchWoodVariant.VARIANT_NAMES) {
                            entries.add(Registries.BLOCK.get(id("bench01_" + variant)).asItem());
                            entries.add(Registries.BLOCK.get(id("bench02_" + variant)).asItem());
                        }
                    })
                    .build()
    );

    /**
     * 测试方块物品组。
     * <p>
     * 在创造模式物品栏中显示为一个独立标签页，包含所有测试/功能验证方块。
     * </p>
     * <ul>
     *     <li>图标：酒柜测试方块 ({@link ChineseCoreBuildingBlocks#wine_cabinet})</li>
     *     <li>显示名称：翻译键 {@code itemGroup.chinese-core-building.group.test}</li>
     *     <li>内容：酒柜测试方块、文字方块测试、单行文字方块测试、单行文字路标测试</li>
     * </ul>
     */
    public static final ItemGroup TEST_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            id("test_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ChineseCoreBuildingBlocks.wine_cabinet))
                    .displayName(Text.translatable(MOD_GROUP + "test"))
                    .entries((context, entries) -> {
                        entries.add(ChineseCoreBuildingBlocks.wine_cabinet.asItem());
                        entries.add(ChineseCoreBuildingBlocks.test_sign.asItem());
                        entries.add(ChineseCoreBuildingBlocks.single_line_sign.asItem());
                        entries.add(ChineseCoreBuildingBlocks.simple_text_sign.asItem());
                    })
                    .build()
    );

    /**
     * 初始化入口。
     * <p>
     * 调用此方法会触发类加载，使所有静态常量（物品组实例）被初始化并注册。
     * 由 {@link com.chinesecorebuilding.ChineseCoreBuildingMod#onInitialize()} 调用。
     * </p>
     */
    public static void initialize() {
        LOGGER.info("ChineseCoreBuildingGroups initialized: ROAD_GROUP={} items, TEST_GROUP={} items",
                ROAD_GROUP.getDisplayStacks().size(), TEST_GROUP.getDisplayStacks().size());
    }
}