package com.chinesecorebuilding.block;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import com.chinesecorebuilding.block.roadSigns.RoadSignsBlock;
import com.chinesecorebuilding.block.roadSigns.SingleLineRoadSignBlock;
import com.chinesecorebuilding.block.street.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 方块注册中心。
 * <p>
 * 负责注册本模组的所有方块及其对应的方块物品。
 * 每个方块通过 {@link #register(String, Block)} 方法统一注册，
 * 同时向方块注册表和物品注册表写入数据。
 * </p>
 * <p>
 * 初始化时机：由 {@link ChineseCoreBuildingMod#onInitialize()} 调用 {@link #initialize()}。
 * </p>
 */
public class ChineseCoreBuildingBlocks {

    // ==================== 路标方块（RoadSignsBlock） ====================

    // ------ 警告标志（Warning Signs） ------
    /** 注意横风标志 */
    public static final Block beware_of_crosswind = register("beware_of_crosswind", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 铁路道口标志 */
    public static final Block crossbuck_symbol = register("crossbuck_symbol", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 01 */
    public static final Block crossroads01 = register("crossroads01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 02 */
    public static final Block crossroads02 = register("crossroads02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 03 */
    public static final Block crossroads03 = register("crossroads03", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 04 */
    public static final Block crossroads04 = register("crossroads04", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 05 */
    public static final Block crossroads05 = register("crossroads05", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 06 */
    public static final Block crossroads06 = register("crossroads06", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 07 */
    public static final Block crossroads07 = register("crossroads07", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 08 */
    public static final Block crossroads08 = register("crossroads08", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 09 */
    public static final Block crossroads09 = register("crossroads09", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 10 */
    public static final Block crossroads10 = register("crossroads10", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 十字路口标志 11 */
    public static final Block crossroads11 = register("crossroads11", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 堤坝路标 01 */
    public static final Block embankment_road01 = register("embankment_road01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 堤坝路标 02 */
    public static final Block embankment_road02 = register("embankment_road02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 左侧落石标志 */
    public static final Block falling_rocks_on_left = register("falling_rocks_on_left", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 右侧落石标志 */
    public static final Block falling_rocks_on_right = register("falling_rocks_on_right", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 驼背桥标志 */
    public static final Block hump_back_bridge = register("hump_back_bridge", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 保持车距标志 */
    public static final Block keep_distance = register("keep_distance", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 车道诱导标志 01 */
    public static final Block lane_induce01 = register("lane_induce01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 车道诱导标志 02 */
    public static final Block lane_induce02 = register("lane_induce02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 车道诱导标志 03 */
    public static final Block lane_induce03 = register("lane_induce03", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 车道诱导标志 04 */
    public static final Block lane_induce04 = register("lane_induce04", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 车道诱导标志 05 */
    public static final Block lane_induce05 = register("lane_induce05", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 左侧绕行标志 */
    public static final Block obstacle_bypass_left = register("obstacle_bypass_left", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 右侧绕行标志 */
    public static final Block obstacle_bypass_right = register("obstacle_bypass_right", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 两侧绕行标志 */
    public static final Block obstacle_bypass_both_sides = register("obstacle_bypass_both_sides", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 前方潮汐车道标志 */
    public static final Block reversible_ahead = register("reversible_ahead", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 两侧变窄标志 */
    public static final Block road_narrows_on_both_sides = register("road_narrows_on_both_sides", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 左侧变窄标志 */
    public static final Block road_narrows_on_left = register("road_narrows_on_left", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 右侧变窄标志 */
    public static final Block road_narrows_on_right = register("road_narrows_on_right", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 道路施工标志 01 */
    public static final Block road_work01 = register("road_work01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 道路施工标志 02 */
    public static final Block road_work02 = register("road_work02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 前方路面不平标志 */
    public static final Block rough_road_ahead = register("rough_road_ahead", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 前方减速带标志 */
    public static final Block speed_hump_ahead = register("speed_hump_ahead", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 条纹符号标志 01 */
    public static final Block stripe_symbol01 = register("stripe_symbol01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 条纹符号标志 02 */
    public static final Block stripe_symbol02 = register("stripe_symbol02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 条纹符号标志 03 */
    public static final Block stripe_symbol03 = register("stripe_symbol03", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 前方交通事故标志 */
    public static final Block traffic_accident_ahead = register("traffic_accident_ahead", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 前方信号灯标志 */
    public static final Block traffic_lights_ahead = register("traffic_lights_ahead", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 隧道标志 */
    public static final Block tunnel = register("tunnel", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 双向交通标志 */
    public static final Block two_way_traffic = register("two_way_traffic", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 残疾人通道标志 01 */
    public static final Block videl_to_people_with_disabilities01 = register("videl_to_people_with_disabilities01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 残疾人通道标志 02 */
    public static final Block videl_to_people_with_disabilities02 = register("videl_to_people_with_disabilities02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 村庄标志 */
    public static final Block village = register("village", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意儿童标志 01 */
    public static final Block watch_for_children01 = register("watch_for_children01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意儿童标志 02 */
    public static final Block watch_for_children02 = register("watch_for_children02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意牲畜标志 */
    public static final Block watch_for_livestock = register("watch_for_livestock", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意非机动车标志 */
    public static final Block watch_for_non_motor_vehicles = register("watch_for_non_motor_vehicles", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意行人标志 01 */
    public static final Block watch_for_pedestrians01 = register("watch_for_pedestrians01", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意行人标志 02 */
    public static final Block watch_for_pedestrians02 = register("watch_for_pedestrians02", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 注意野生动物标志 */
    public static final Block watch_for_wild_animals = register("watch_for_wild_animals", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 禁令标志（Prohibition Signs） ------
    /** 限制轴重标志（支持单行文字编辑） */
    public static final Block axle_weight_limit = register("axle_weight_limit", new SingleLineRoadSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止驶入标志 */
    public static final Block do_not_enter = register("do_not_enter", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 解除限速标志 */
    public static final Block end_of_km_h = register("end_of_km_h", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 解除禁止超车标志 */
    public static final Block end_of_no_overtaking = register("end_of_no_overtaking", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 会车让行标志 */
    public static final Block give_way_to_oncoming_vehicles = register("give_way_to_oncoming_vehicles", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 限制高度标志（支持单行文字编辑） */
    public static final Block height_limit = register("height_limit", new SingleLineRoadSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 限速且禁止驶入标志（支持单行文字编辑） */
    public static final Block km_h_and_no_entry = register("km_h_and_no_entry", new SingleLineRoadSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 仅限机动车标志 */
    public static final Block motor_vehicles_only = register("motor_vehicles_only", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止鸣笛标志 */
    public static final Block no_honking = register("no_honking", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止大型客车标志 */
    public static final Block no_large_buses = register("no_large_buses", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止小型客车标志 */
    public static final Block no_mini_buses = register("no_mini_buses", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止机动车标志 */
    public static final Block no_motor_vehicles = register("no_motor_vehicles", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止超车标志 */
    public static final Block no_overtaking = register("no_overtaking", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止停车标志 */
    public static final Block no_parking = register("no_parking", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止行人标志 */
    public static final Block no_pedestrians = register("no_pedestrians", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止停留标志 */
    public static final Block no_stoping = register("no_stoping", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止直行和右转标志 */
    public static final Block no_straight_thru_or_right_turn = register("no_straight_thru_or_right_turn", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止直行和左转标志 */
    public static final Block no_straight_thru_or_left_turn = register("no_straight_thru_or_left_turn", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止拖挂车标志 */
    public static final Block no_trailers_or_semi_teailers = register("no_trailers_or_semi_teailers", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止货车标志 */
    public static final Block no_trucks = register("no_trucks", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止左转标志 */
    public static final Block no_turn_left = register("no_turn_left", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止右转标志 */
    public static final Block no_turn_right = register("no_turn_right", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止直行标志 */
    public static final Block no_turn_straight = register("no_turn_straight", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止转弯标志 */
    public static final Block no_turns = register("no_turns", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止掉头标志 */
    public static final Block no_u_turn = register("no_u_turn", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 停车让行标志 */
    public static final Block stop = register("stop", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 停车检查标志 */
    public static final Block stop_for_inspection = register("stop_for_inspection", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 区域限制标志（自定义偏移量） */
    public static final Block this_area = register("this_area", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque(), 2.0f));
    /** 限制质量标志（支持单行文字编辑） */
    public static final Block weight_limit = register("weight_limit", new SingleLineRoadSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 限制宽度标志（支持单行文字编辑） */
    public static final Block width_limit = register("width_limit", new SingleLineRoadSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 减速让行标志 */
    public static final Block yield = register("yield", new RoadSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ==================== 街道设施（StreetBlocks） ====================

    // ------ 地面装饰 ------
    /** 植草砖 */
    public static final Block grass_paver01 = register("grass_paver01", new GrassPaverBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 井盖01（模型纹理变量为 "1"，静态指定贴图） */
    public static final Block manhole_cover01 = register("manhole_cover01", new ManholeCoverBlock(
            FabricBlockSettings.create().strength(4.0f).nonOpaque(),
            "1", "chinese-core-building:block/manhole_cover01"));
    /** 井盖02（模型纹理变量为 "2"，静态指定贴图） */
    public static final Block manhole_cover02 = register("manhole_cover02", new ManholeCoverBlock(
            FabricBlockSettings.create().strength(4.0f).nonOpaque(),
            "2", "chinese-core-building:block/manhole_cover02"));
    /** 井盖03（模型纹理变量为 "2"，静态指定贴图） */
    public static final Block manhole_cover03 = register("manhole_cover03", new ManholeCoverBlock(
            FabricBlockSettings.create().strength(4.0f).nonOpaque(),
            "2", "chinese-core-building:block/manhole_cover03"));
    /** 盲道01 */
    public static final Block tactile_paving_tile01 = register("tactile_paving_tile01", new TactilePavingBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 盲道02 */
    public static final Block tactile_paving_tile02 = register("tactile_paving_tile02", new TactilePavingBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 道路边缘 -------
    /** 马路牙子 */
    public static final Block curb = register("curb", new CurbBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 建筑附着 ------
    /** 门牌号 */
    public static final Block door_plate = register("door_plate", new DoorPlateBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 公交站设施 ------
    /** 公交站牌（支持多行文字编辑） */
    public static final Block bus_stop_sign = register("bus_stop_sign", new BusStopSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 公交站公告牌 */
    public static final Block bus_stop_notice_board = register("bus_stop_notice_board", new BusStopNoticeBoardBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 公交站顶棚（Z轴偏移-16） */
    public static final Block bus_stop_roof = register("bus_stop_roof", new BusStopRoofBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 公交站顶棚支架（Z轴偏移-16） */
    public static final Block bus_stop_roof_bracket = register("bus_stop_roof_bracket", new BusStopRoofBracketBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 公交站柱（轴向左右连接，无中间段变体） */
    public static final Block bus_stop_pole = register("bus_stop_pole", new BusStopPoleBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 长椅（轴向左右连接） ------
    /** 长椅01（可首尾相连） */
    public static final Block bench01 = register("bench01", new BenchBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 长椅02（可首尾相连） */
    public static final Block bench02 = register("bench02", new BenchBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 长椅03（可首尾相连） */
    public static final Block bench03 = register("bench03", new BenchBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 长椅04（独立长椅，无连接特性） */
    public static final Block bench04 = register("bench04", new Bench04Block(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 其他街道设施 ------
    /** 监控摄像头（整体4向朝向 + 头朝向切换模型变体） */
    public static final Block monitor01 = register("monitor01", new Monitor01Block(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 警示灯（发光与贴图切换为待定功能，当前渲染静态模型） */
    public static final Block warninglight = register("warninglight", new WarningLightBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 电力杆柱（横担已拆分为独立方块） */
    public static final Block utility_pole = register("utility_pole", new UtilityPoleBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 电力杆横担01 */
    public static final Block crossarm01 = register("crossarm01", new CrossarmBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 电力杆横担02 */
    public static final Block crossarm02 = register("crossarm02", new CrossarmBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 配电与消防设施 ------
    /** 配电箱01 */
    public static final Block electrical_box01 = register("electrical_box01", new ElectricalBoxBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 配电箱02 */
    public static final Block electrical_box02 = register("electrical_box02", new ElectricalBoxBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 配电箱03（Y 轴抬升 4 像素） */
    public static final Block electrical_box03 = register("electrical_box03", new ElectricalBoxBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque(), 4.0f));
    /** 应急电话亭 */
    public static final Block emergency_telephone_booth = register("emergency_telephone_booth", new EmergencyTelephoneBoothBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 消防栓 */
    public static final Block fire_hydrant01 = register("fire_hydrant01", new FireHydrantBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 消防栓护柱 */
    public static final Block fire_hydrant_bollard = register("fire_hydrant_bollard", new FireHydrantBollardBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 消防三通连接器 */
    public static final Block siamese_connection = register("siamese_connection", new SiameseConnectionBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 标牌与护栏 ------
    /** 绿化带护栏 */
    public static final Block green_belt_guardrail01 = register("green_belt_guardrail01", new GreenBeltGuardrailBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 禁止停车标牌 */
    public static final Block no_parking_signs = register("no_parking_signs", new NoParkingSignsBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 告示板 */
    public static final Block notice_board_01 = register("notice_board_01", new NoticeBoardBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 停车缴费二维码牌 */
    public static final Block parking_fee_qr_code = register("parking_fee_qr_code", new ParkingFeeQrCodeBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 照明与新能源设施 ------
    /** 路灯 */
    public static final Block street_lamp = register("street_lamp", new StreetLampBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 路灯杆 */
    public static final Block street_lamp_pole01 = register("street_lamp_pole01", new StreetLampPoleBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 太阳能板 */
    public static final Block solar_panel01 = register("solar_panel01", new SolarPanelBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ------ 交通信号设施 ------
    /** 交通信号灯01 */
    public static final Block traffic_light01 = register("traffic_light01", new TrafficLightBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯02 */
    public static final Block traffic_light02 = register("traffic_light02", new TrafficLightBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯04 */
    public static final Block traffic_light04 = register("traffic_light04", new TrafficLightBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯杆 */
    public static final Block traffic_pole = register("traffic_pole", new TrafficPoleBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯杆底座 */
    public static final Block traffic_pole_base01 = register("traffic_pole_base01", new TrafficPoleBaseBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯横杆01 */
    public static final Block traffic_pole_horizontal01 = register("traffic_pole_horizontal01", new TrafficPoleHorizontalBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));
    /** 交通信号灯横杆02 */
    public static final Block traffic_pole_horizontal02 = register("traffic_pole_horizontal02", new TrafficPoleHorizontalBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    // ==================== 测试方块 ====================

    /** 酒柜测试方块（验证插件链） */
    public static final Block wine_cabinet = register("wine_cabinet", new WineCabinetBlock());

    /** 文字方块测试（公共文字功能参考实现） */
    public static final Block test_sign = register("test_sign", new TestSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    /** 单行文字方块测试（公共文字功能单行模式实现） */
    public static final Block single_line_sign = register("single_line_sign", new SingleLineSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    /** 简化版文字方块测试（简化 GUI，隐藏位置参数） */
    public static final Block simple_text_sign = register("simple_text_sign", new SimpleTextSignBlock(FabricBlockSettings.create().strength(4.0f).nonOpaque()));

    /**
     * 统一注册方块及其对应的方块物品。
     * <p>
     * 执行两步注册：
     * <ol>
     *     <li>将方块注册到 {@link Registries#BLOCK}，ID 为 {@code chinese-core-building:path}</li>
     *     <li>自动创建 {@link BlockItem} 并注册到 {@link Registries#ITEM}，使方块可放入物品栏</li>
     * </ol>
     * </p>
     *
     * @param path  方块注册名（如 "embankment_road01"）
     * @param block 方块实例
     * @param <T>   方块类型，用于保留具体类型信息
     * @return 传入的方块实例（支持链式调用）
     */
    private static <T extends Block> T register(String path, T block) {
        // 注册方块到方块注册表
        Registry.register(Registries.BLOCK, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), block);
        // 自动创建对应的方块物品并注册到物品注册表
        Registry.register(Registries.ITEM, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
        return block;
    }

    /**
     * 初始化入口。
     * <p>
     * 调用此方法会触发类加载，使所有静态常量（方块实例）被初始化并注册。
     * 同时触发长椅木材变种的批量注册（bench01 / bench02 各 13 种木材）。
     * 由 {@link ChineseCoreBuildingMod#onInitialize()} 调用。
     * </p>
     */
    public static void initialize() {
        // 批量注册 bench01 / bench02 的木材变种（共 26 个独立方块）
        BenchWoodVariant.registerAll();
        // 批量注册街道设施系列变体（长椅03/04、公交站、告示板01、盲道）
        TextureVariantRegistry.registerAll();
        // 批量注册街道护栏 / 路障 / 隔离设施批次（24 个方块：基础 + 纹理变种）
        StreetGuardrailBlocks.initialize();
    }
}